package io.felipepoliveira.specops.api.features.auth.dto

import io.felipepoliveira.specops.features.auth.dto.UserAgentDTO
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class AuthenticateWithEmailAndPasswordDTO(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    val password: String,

    @field:Valid
    val userAgent: UserAgentDTO?
)