package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.components.DAO

abstract class BaseMockedDAO<Key, Type> : DAO<Key, Type> {

    /**
     * Store the mocked database state
     */
    protected val database: MutableList<Type> = mutableListOf()

    /**
     * Clear all state contained in the mocked database
     */
    fun clearContext() {
        database.clear()
    }

    /**
     * Add an item into the mocked test context
     */
    fun addToContext(o: Type) {
        database.add(o)
    }

    override fun delete(o: Type) {
        removeFromContext(o)
    }

    override fun persist(o: Type): Type {
        addToContext(o)
        return o
    }

    /**
     * Remove an item from the database context
     */
    abstract fun removeFromContext(o: Type)

    override fun update(o: Type): Type {
        return o
    }
}