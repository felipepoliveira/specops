package io.felipepoliveira.specops.features.auth.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Duration
import java.util.UUID

data class RotateRefreshTokenDTO(
    /**
     * The session authentication code
     */
    @field:NotBlank
    val authenticationCode: String,

    /**
     * How much time the session should endure
     */
    @field:NotNull
    val sessionDuration: Duration,

    /**
     * The session identifier
     */
    @field:NotNull
    val sessionId: UUID,
)