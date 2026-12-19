package io.felipepoliveira.specops.api.features.auth.viewmodel

import io.felipepoliveira.specops.features.auth.RefreshTokenModel
import io.felipepoliveira.specops.features.auth.UserAgentType
import java.time.Instant
import java.util.UUID

data class SessionViewModel(
    val sessionId: UUID,
    val issuedAt: Instant,
    val expiresAt: Instant,
    val originalClientIpAddress: String?,
    val userAgentType: UserAgentType?,
    val userAgentName: String?
) {
    companion object {
        fun from(sessions: Collection<RefreshTokenModel>): Collection<SessionViewModel> {
            return sessions.map { s -> SessionViewModel(s) }
        }
    }

    constructor(source: RefreshTokenModel) : this(
        sessionId = source.sessionId,
        issuedAt = source.issuedAt,
        expiresAt = source.expiresAt,
        originalClientIpAddress = source.originalClientIpAddress,
        userAgentType = source.userAgentType,
        userAgentName = source.userAgentName,
    )
}