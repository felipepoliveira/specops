package io.felipepoliveira.specops.features.organizationmemberinvite

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrganizationModel
import java.util.UUID

interface OrganizationMemberInviteDAO : DAO<Long, OrganizationMemberInviteModel> {
    /**
     * Find a OrganizationMemberInviteModel identified by its organization and e-mail
     */
    fun findByOrganizationAndEmail(organization: OrganizationModel, email: String): OrganizationMemberInviteModel?

    /**
     * Find a OrganizationMemberInviteModel identified by its public UUID
     */
    fun findByUuid(uuid: UUID): OrganizationMemberInviteModel?

    /**
     * Fetch the OrganizationMemberInviteModel from the database using pagination
     */
    fun search(organization: OrganizationModel, searchCriteria: SearchCriteria, pagination: PaginationSearchParams): PaginationResult<OrganizationMemberInviteModel>
}

data class SearchCriteria(
    /**
     * The query therm used to find the invitation(s)
     */
    val query: String? = null,

    /**
     * The order direction
     */
    val orderDirection: OrderDirection? = null,

    /**
     * The field used as order field
     */
    val orderField: OrderField? = null,
)

enum class OrderField {
    EMAIL,
    EXPIRES_AT,
}
