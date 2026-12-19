package io.felipepoliveira.specops.features.useraccount.dto

import io.felipepoliveira.specops.config.SupportedLanguage
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class SendEmailConfirmationMailDTO(
    @field:Email
    @field:NotBlank
    val email : String,

    @field:NotNull
    val language: SupportedLanguage,
)