package io.felipepoliveira.specops.features.auth.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Duration

data class CreateRefreshTokenDTO(
    /**
     * The IP address of the client that requested the refresh token creation
     */
    @field:NotNull
    @field:Size(max = 255)
    val originalClientIpAddress: String,
    /**
     * The refresh token session duration
     */
    @field:NotNull
    val sessionDuration: Duration,

    /**
     * Contains information about the user agent. Should be provided by the client
     */
    @field:Valid
    val userAgent: UserAgentDTO?,
)