package io.felipepoliveira.specops.features.useraccount

import jakarta.validation.constraints.NotBlank

data class UpdatePasswordWithTokenDTO(
    /**
     * The user new password
     */
    @field:NotBlank
    val newPassword: String,

    /**
     * The verification code
     */
    @field:NotBlank
    val token: String
)