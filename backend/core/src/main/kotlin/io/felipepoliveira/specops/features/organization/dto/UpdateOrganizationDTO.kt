package io.felipepoliveira.specops.features.organization.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class UpdateOrganizationDTO(
    /**
     * The new organization name. Must have between 3 and 80 characters and can not start or end with blank spaces
     */
    @field:NotBlank
    @field:Pattern(regexp = "^\\S(?:.*\\S)?$")
    @field:Size(min = 3, max = 80)
    val name: String,
)
