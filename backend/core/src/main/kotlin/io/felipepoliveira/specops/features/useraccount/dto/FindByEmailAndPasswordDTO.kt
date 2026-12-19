package io.felipepoliveira.specops.features.useraccount.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class FindByEmailAndPasswordDTO(
    @field:NotBlank
    @field:Email
    val email: String,

    @field:NotBlank
    val password: String
)