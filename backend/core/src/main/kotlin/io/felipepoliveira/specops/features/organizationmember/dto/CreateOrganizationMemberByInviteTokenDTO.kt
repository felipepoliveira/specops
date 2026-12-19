package io.felipepoliveira.specops.features.organizationmember.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateOrganizationMemberByInviteTokenDTO(
    /**
     * The verification token sent to the target member e-mail
     */
    @field:NotNull
    @field:NotBlank
    val token: String,
)