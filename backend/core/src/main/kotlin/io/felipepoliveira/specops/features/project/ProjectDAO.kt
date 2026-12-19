package io.felipepoliveira.specops.features.project

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.projectmember.ProjectMemberModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import java.util.UUID

interface ProjectDAO : DAO<Long, ProjectModel> {
    /**
     * Find a ProjectModel identified by its organization and name
     */
    fun findByOrganizationAndName(organization: OrganizationModel, name: String): ProjectModel?
    /**
     * Find a ProjectModel identified by its UUID
     */
    fun findByUuid(uuid: UUID): ProjectModel?

    /**
     * Search for all projects owned by the given organization
     */
    fun searchByOrganization(
        organization: OrganizationModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel>

    /**
     * Search for all projects where the given user is a member
     */
    fun searchByMembership(
        member: OrganizationMemberModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel>
}

data class SearchCriteria(
    val query: String?,
    val orderField: OrderField?,
    val orderDirection: OrderDirection?,
)

enum class OrderField {
    NAME
}