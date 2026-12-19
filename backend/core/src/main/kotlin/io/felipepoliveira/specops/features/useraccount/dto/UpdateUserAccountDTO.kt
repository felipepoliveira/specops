package io.felipepoliveira.specops.features.useraccount.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateUserAccountDTO(
    @field:NotBlank
    @field:Size(min = 1, max = 80)
    val name: String,
)