package io.felipepoliveira.specops.features.auth

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import java.util.UUID

interface RefreshTokenDAO : DAO<Long, RefreshTokenModel> {

    /**
     * Delete all expired tokens in the database
     */
    fun deleteAllExpired()

    /**
     *
     */
    fun deleteAllFromSessionId(sessionId: UUID)

    /**
     * Find a RefreshTokenModel identified by the given session ID
     */
    fun findBySessionId(sessionId: UUID): RefreshTokenModel?

    /**
     * Return all refresh tokens owned by the given user
     */
    fun findByUser(user: UserAccountModel, paginationParams: PaginationSearchParams): PaginationResult<RefreshTokenModel>
}