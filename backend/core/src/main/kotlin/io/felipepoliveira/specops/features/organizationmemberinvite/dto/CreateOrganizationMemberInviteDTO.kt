package io.felipepoliveira.specops.features.organizationmemberinvite.dto

import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class CreateOrganizationMemberInviteDTO(
    /**
     * The e-mail of the invite recipient
     */
    @field:Email
    @field:NotBlank
    @field:Size(max = 255)
    val email: String,

    /**
     * The roles that will be associated to the organization member when it will be invited
     */
    @field:NotNull
    val roles: Set<OrganizationMemberRole>
)
