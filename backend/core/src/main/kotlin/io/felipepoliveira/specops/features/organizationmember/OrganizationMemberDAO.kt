package io.felipepoliveira.specops.features.organizationmember

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import java.util.UUID

interface OrganizationMemberDAO : DAO<Long, OrganizationMemberModel> {
    /**
     * Find a member in the given OrganizationModel identified by the given UserAccountModel
     */
    fun findByOrganizationAndUser(organization: OrganizationModel, user: UserAccountModel): OrganizationMemberModel?

    /**
     * Find an organization member identified by its UUID
     */
    fun findByUuid(uuid: UUID): OrganizationMemberModel?
    /**
     * Find all members that exists in the given organization
     */
    fun search(organization: OrganizationModel, search: SearchCriteria, pagination: PaginationSearchParams): PaginationResult<OrganizationMemberModel>
}

data class SearchCriteria(
    /**
     * The query used for filters. Will be applied to fields:
     * - name
     */
    val query: String?,

    /**
     * The field used to apply order in search criteria
     */
    val orderField: OrderField?,

    /**
     * The order direction
     */
    val orderDirection: OrderDirection?,
)

enum class OrderField {
    EMAIL,
    NAME
}