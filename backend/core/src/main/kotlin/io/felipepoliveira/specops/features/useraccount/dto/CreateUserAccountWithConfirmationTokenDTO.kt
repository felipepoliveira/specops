package io.felipepoliveira.specops.features.useraccount.dto

import io.felipepoliveira.specops.config.SupportedLanguage
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class CreateUserAccountWithConfirmationTokenDTO(
    /**
     * The name used in the user account
     */
    @field:NotBlank
    @field:Size(min = 1, max = 80)
    val name: String,

    /**
     * The user account password
     */
    @field:NotBlank
    val password: String,

    /**
     * The preferred language of the user account
     */
    @field:NotNull
    val preferredLanguage: SupportedLanguage,

    /**
     * The email confirmation token
     */
    @field:NotBlank
    val token: String,

    /**
     * The verification code used to validate the token
     */
    @field:NotBlank
    val verificationCode: String,
)