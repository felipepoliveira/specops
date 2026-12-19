package io.felipepoliveira.specops.components

/**
 * Represents a data persistence layer named as DAO (Data Access Object)
 */
interface DAO<Key, Type> {
    /**
     * Remove an entity from repository
     */
    fun delete(o: Type)
    /**
     * Persist the object into the database
     */
    fun persist(o: Type): Type

    /**
     * Update the object in the database
     */
    fun update(o: Type): Type
}