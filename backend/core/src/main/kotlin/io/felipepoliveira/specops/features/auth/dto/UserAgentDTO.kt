package io.felipepoliveira.specops.features.auth.dto

import io.felipepoliveira.specops.features.auth.UserAgentType
import jakarta.validation.constraints.Size

data class UserAgentDTO (
    /**
     * The type of user agent used in the refresh token creation
     */
    val type: UserAgentType?,

    /**
     * The user agent name
     */
    @field:Size(max = 255)
    val name: String?,
)