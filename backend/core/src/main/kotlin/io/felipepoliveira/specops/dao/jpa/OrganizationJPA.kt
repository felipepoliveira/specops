package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.organization.OrderField
import io.felipepoliveira.specops.features.organization.OrganizationDAO
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organization.SearchCriteria
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class OrganizationJPA : OrganizationDAO, BaseJPA<Long, OrganizationModel>(){

    override fun countByOwner(owner: UserAccountModel): Long {
        return query("o")
            .where("o.owner.id").isEquals(owner.id)
            .build().prepareCount()
            .fetchFirst<Long>() ?: 0L
    }

    override fun findByUuid(uuid: UUID): OrganizationModel? {
        return query("o")
            .where("o.uuid").isEquals(uuid)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun findByOwnerAndName(
        owner: UserAccountModel,
        name: String
    ): OrganizationModel? {
        return query("o")
            .where("o.owner.id").isEquals(owner.id)
            .and("o.name").isEquals(name)
            .build().prepareQuery()
            .fetchFirst()


    }

    override fun searchByOwner(
        owner: UserAccountModel,
        criteria: SearchCriteria,
        paginationParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel> {
        return paginatedQuery(paginationParams) {

            // set primary filter
            val queryCriteria = query("o")
                .where("o.owner.id").isEquals(owner.id)

            // add criteria
            if (!criteria.query.isNullOrBlank()) {
                queryCriteria.and("o.name").startsWith(criteria.query)
            }

            // set order
            queryCriteria.build().orderBy(
                field = when (criteria.orderField) {
                    OrderField.NAME, null -> "o.name"
                },
                direction = criteria.orderDirection ?: OrderDirection.ASC
            )
        }
    }

    override fun searchByMember(
        member: UserAccountModel,
        criteria: SearchCriteria,
        paginationParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel> {
        return paginatedQuery(paginationParams) {

            // set primary filter. (organization, user) is unique so the join does not duplicate rows
            val query = query("o")
            query.join("o.members", "m")
            val queryCriteria = query.where("m.user.id").isEquals(member.id)

            // add criteria
            if (!criteria.query.isNullOrBlank()) {
                queryCriteria.and("o.name").startsWith(criteria.query)
            }

            // set order
            query.orderBy(
                field = when (criteria.orderField) {
                    OrderField.NAME, null -> "o.name"
                },
                direction = criteria.orderDirection ?: OrderDirection.ASC
            )
        }
    }

    override fun entityName(): String = OrganizationModel::class.java.name

}
