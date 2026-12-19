package io.felipepoliveira.specops.features.useraccount.dto

import jakarta.validation.constraints.NotBlank

data class UpdatePasswordDTO(
    /**
     * The current user password
     */
    @field:NotBlank
    val currentPassword: String,

    /**
     * The new password
     */
    @field:NotBlank
    val newPassword: String
)