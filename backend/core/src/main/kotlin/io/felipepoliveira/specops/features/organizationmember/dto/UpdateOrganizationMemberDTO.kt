package io.felipepoliveira.specops.features.organizationmember.dto

import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import jakarta.validation.constraints.NotNull

data class UpdateOrganizationMemberDTO(
    /**
     * The roles associated with the organization member
     */
    @field:NotNull
    val roles: Set<OrganizationMemberRole>
)