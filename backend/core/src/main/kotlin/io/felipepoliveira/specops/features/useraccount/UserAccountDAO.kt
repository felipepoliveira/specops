package io.felipepoliveira.specops.features.useraccount

import io.felipepoliveira.specops.components.DAO
import java.util.UUID

/**
 * DAO specification for UserAccountModel
 */
interface UserAccountDAO : DAO<Long, UserAccountModel> {
    /**
     * Find a UserAccountModel identified by its email field
     */
    fun findByEmail(email: String): UserAccountModel?

    /**
     * Find a UserAccountModel identified by its uuid
     */
    fun findByUuid(uuid: UUID): UserAccountModel?
}