package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationCount
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchAll
import io.felipepoliveira.specops.extensions.fetchFirst
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import jakarta.persistence.Query

abstract class BaseJPA<Key, Type> : DAO<Key, Type> {

    @PersistenceContext
    lateinit var entityManager: EntityManager

    abstract fun entityName(): String

    override fun delete(o: Type) {
        entityManager.remove(o)
    }

    override fun persist(o: Type): Type {
        entityManager.persist(o)
        return o
    }

    /**
     * Merge the state of the given entity into the persistence context so its changes are written to the database.
     * Returns the managed instance, which may be a different object than [o] if it was detached. Requires an
     * active transaction
     */
    override fun update(o: Type): Type {
        return entityManager.merge(o)
    }

    fun query(alias: String) = QueryCriteria(entityManager, alias, entityName())

    fun <T> paginatedQuery(
        paginationSearchParams: PaginationSearchParams,
        queryBuilder: () -> QueryCriteria
    ) = JPAPaginationResult<T>(paginationSearchParams, queryBuilder())
}

class JPAPaginationResult<T>(
    paginationSearchParams: PaginationSearchParams,
    val query: QueryCriteria,
) : PaginationResult<T>(paginationSearchParams) {
    init {
        if (query.fields.fields.size != 1) {
            throw IllegalArgumentException("Pagination query must have exactly one field. Given: ${query.fields.fields}")
        }
    }
    override fun count(): PaginationCount {
        val totalNumberOfRecords = query.prepareCount().fetchFirst<Long>() ?: throw RuntimeException(
            "Expected a Long result from query but it returned null"
        )
        return PaginationCount(
            itemsPerPage = this.paginationSearchParams.itemsPerPage.toLong(),
            totalItems = totalNumberOfRecords,
        )
    }

    override fun data(): Collection<T> {
        query.limit = paginationSearchParams.itemsPerPage
        query.offset = ((paginationSearchParams.page - 1) * paginationSearchParams.itemsPerPage).toInt()

        return query.prepareQuery().fetchAll()
    }

}

class QueryCriteria(
    private val entityManager: EntityManager,
    private val typeAlias: String,
    private val entityName: String,
) {

    /**
     * Store the fields that should be returned from the query
     */
    internal var fields = FieldsClause(typeAlias)

    /**
     * Store the JOIN clause
     */
    private var join = JoinClause(this)

    /**
     * If defined, will set a limit to the query result count
     */
    var limit: Int? = null

    /**
     * If defined, will skip the given number of records
     */
    var offset: Int? = null

    /**
     * Store the order clause
     */
    private var order: OrderClause? = null

    /**
     * Store the Where clause with filter criteria
     */
    private val where = WhereClause(this)

    /**
     * Store the fields that should be returned from the query
     */
    fun fields(vararg fields: String): QueryCriteria {
        this.fields = FieldsClause(*fields)
        return this
    }

    fun join(joinFieldDeclaration: String, joinFieldAlias: String): QueryCriteria {
        this.join.add(joinFieldDeclaration, joinFieldAlias)
        return this
    }

    fun prepareDelete(): Query {
        val query = createQuery(
            "DELETE FROM $entityName $typeAlias ${where.toHql()}"
        )

        return query
    }

    /**
     * Create the query object that will trigger the query
     */
    fun prepareQuery(): Query {
        val hql = "SELECT ${fields.toHql()} FROM $entityName $typeAlias ${join.toHql()}  ${where.toHql()} ${order?.toHql() ?: ""}"
        val query = createQuery(
            hql = hql
        )

        // set pointer position
        if (limit != null) {
            query.maxResults = limit ?: 0
        }
        if (offset != null) {
            query.firstResult = offset ?: 0
        }

        return query
    }

    /**
     * Create a query that counts the records matched by this criteria. Order and pointer position
     * are ignored and the fields of this criteria are left untouched
     */
    fun prepareCount(): Query {
        if (fields.fields.size != 1) {
            throw IllegalArgumentException("Count query must have exactly one field. Given: ${fields.fields}")
        }

        return createQuery(
            "SELECT ${FieldsClause.count(fields.fields[0])} FROM $entityName $typeAlias ${join.toHql()} ${where.toHql()}"
        )
    }

    private fun createQuery(hql: String): Query {
        val query = entityManager.createQuery(hql)

        // set the values from WHERE clause
        where.criteria.forEachIndexed { i, c ->

            if (c is WhereFieldComparatorCriteria) {
                // ignore if null
                if (c.value == null) {
                    return@forEachIndexed
                }
                query.setParameter("p$i", c.value)
            }
        }

        return query
    }

    fun orderBy(field: String, direction: OrderDirection = OrderDirection.ASC): QueryCriteria {
        order = OrderClause(field, direction)
        return this
    }

    fun where() = where

    fun where(field: String): WhereConnectorClause {
        return where.and(field)
    }
}

class FieldsClause(
    vararg val fields: String,
) {
    companion object {
        fun count(field: String) = "COUNT($field)"
    }

    fun toHql(): String {
        if (fields.isEmpty()) {
            throw IllegalArgumentException("Fields cannot be empty")
        }

        return fields.joinToString(",")
    }
}

class JoinClause(
    queryCriteria: QueryCriteria,
) {
    private var joinDeclarations: MutableMap<String, String> = mutableMapOf()

    fun add(joinDeclaration: String, joinedFieldAlias: String): JoinClause {
        joinDeclarations[joinDeclaration] = joinedFieldAlias
        return this
    }

    fun toHql(): String {
        // if no join declarations are defined
        if (joinDeclarations.isEmpty()) {
            return ""
        }

        return joinDeclarations.map { entry -> "JOIN ${entry.key} ${entry.value}" }.joinToString(" ")
    }
}

class OrderClause(
    val field: String,
    val orderClause: OrderDirection
) {
    fun toHql(): String {
        return "ORDER BY $field $orderClause"
    }
}

class WhereClause(
    private val queryCriteria: QueryCriteria
) {
    val criteria = mutableListOf<WhereCriteria>()

    /**
     * Add a new criteria using AND connector
     */
    fun and(field: String) = WhereConnectorClause(this, WhereConnector.AND, field)

    /**
     * Return the instance of QueryCriteria that store this WhereClause instance so the user
     * can keep defining it
     */
    fun build(): QueryCriteria {
        return queryCriteria
    }

    fun openConditionGroup(connector: WhereConnector, field: String) = WhereConnectorClause(
        this,
        connector,
        field,
        prefix = "("
    )

    fun closeConditionGroup(): WhereClause {
        criteria.add(WhereCustomClauseCriteria(")"))
        return this
    }

    /**
     * Add a new criteria using OR connector
     */
    fun or(field: String) = WhereConnectorClause(this, WhereConnector.OR, field)

    fun toHql(): String {
        // if no criteria is set return empty criteria
        if (criteria.isEmpty()) return ""

        val strBuilder = StringBuilder("WHERE ")
        var previousCriteria: WhereCriteria? = null
        criteria.forEachIndexed { index, c ->
            strBuilder.append(c.toHql(criteriaIndex = index) + " ")
            previousCriteria = c
        }

        return strBuilder.toString()
    }
}

class WhereConnectorClause(
    private val whereClause: WhereClause,
    private val connector: WhereConnector,
    private val field: String,
    private val prefix: String = ""
) {

    fun isEquals(value: Any?) = addCriteria(WhereComparator.EQUALS, value)

    fun notEquals(value: Any?) = addCriteria(WhereComparator.NOT_EQUALS, value)

    fun lessThan(value: Any) = addCriteria(WhereComparator.LESS_THAN, value)

    fun lessThanOrEquals(value: Any) = addCriteria(WhereComparator.LESS_THAN_OR_EQUALS, value)

    fun greaterThan(value: Any) = addCriteria(WhereComparator.GREATER_THAN, value)

    fun greaterThanOrEquals(value: Any) = addCriteria(WhereComparator.GREATER_THAN_OR_EQUALS, value)

    fun like(value: Any?) = addCriteria(WhereComparator.LIKE, value)

    fun isIn(value: Collection<Any>) = addCriteria(WhereComparator.IN, value)

    fun isNotIn(value: Collection<Any>) = addCriteria(WhereComparator.NOT_IN, value)

    private fun addCriteria(comparator: WhereComparator, value: Any?, escapeChar: Char? = null): WhereClause {
        whereClause.criteria.add(WhereFieldComparatorCriteria(
            connector,
            field,
            comparator,
            value,
            escapeChar = escapeChar,
            prefix = prefix
        ))

        return whereClause
    }

    /**
     * Match values that start with the given prefix. LIKE wildcards in the prefix are escaped
     * so they are matched literally
     */
    fun startsWith(value: String) = addCriteria(WhereComparator.LIKE, "$value%", LIKE_ESCAPE_CHAR)

    companion object {
        /**
         * Escape character used in LIKE expressions. Avoids backslash as some databases also
         * treat it as an escape character inside string literals
         */
        const val LIKE_ESCAPE_CHAR = '!'
    }
}

abstract class  WhereCriteria() {
    abstract fun toHql(criteriaIndex: Int): String
}

data class WhereCustomClauseCriteria(
    val hql: String,
) : WhereCriteria() {
    override fun toHql(criteriaIndex: Int): String {
        return hql
    }
}

data class WhereFieldComparatorCriteria(
    val connector: WhereConnector,
    val field: String,
    val comparator: WhereComparator,
    val value: Any?,
    val escapeChar: Char? = null,
    val prefix: String = ""
) : WhereCriteria() {


    override fun toHql(criteriaIndex: Int): String {
        val connectorHql = "${if (criteriaIndex != 0) connector else ""}"
        val valueHql = if (value == null) "" else if (value is Collection<*>) "(:p$criteriaIndex)" else ":p$criteriaIndex"
        return when (connector) {
            WhereConnector.AND, WhereConnector.OR -> "$connectorHql $prefix$field ${comparator.symbol} $valueHql" +
                    (if (escapeChar == null) "" else " ESCAPE '$escapeChar'")
        }
    }
}

enum class WhereConnector {
    AND,
    OR,
}

enum class WhereComparator(
    val symbol: String,
) {
    EQUALS("="),
    NOT_EQUALS("<>"),
    LESS_THAN("<"),
    LESS_THAN_OR_EQUALS("<="),
    GREATER_THAN(">"),
    GREATER_THAN_OR_EQUALS(">="),
    IN("IN"),
    NOT_IN("NOT IN"),
    LIKE("LIKE")
    ;
}

