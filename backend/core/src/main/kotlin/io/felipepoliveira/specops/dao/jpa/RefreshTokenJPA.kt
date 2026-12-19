package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.auth.RefreshTokenDAO
import io.felipepoliveira.specops.features.auth.RefreshTokenModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID


@Repository
class RefreshTokenJPA : RefreshTokenDAO, BaseJPA<Long, RefreshTokenModel>() {
    override fun deleteAllExpired() {
        query("r")
            .where("r.expiresAt").lessThan(Instant.now())
            .build()
            .prepareDelete()
            .executeUpdate()
    }

    override fun deleteAllFromSessionId(sessionId: UUID) {
        query("r")
            .where("r.sessionId").isEquals(sessionId)
            .build()
            .prepareDelete()
            .executeUpdate()
    }

    override fun findBySessionId(sessionId: UUID): RefreshTokenModel? {
        return query("r")
            .where("r.sessionId").isEquals(sessionId)
            .build()
            .prepareQuery()
            .fetchFirst()
    }

    override fun findByUser(user: UserAccountModel, paginationParams: PaginationSearchParams): PaginationResult<RefreshTokenModel> {
        return paginatedQuery(paginationParams) {
            query("r")
                .where("r.user.id").isEquals(user.id)
                .build()
        }
    }

    override fun entityName(): String = RefreshTokenModel::class.java.name
}