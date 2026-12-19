package io.felipepoliveira.specops.features.projectmember

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.project.ProjectModel
import java.util.UUID

interface ProjectMemberDAO : DAO<Long, ProjectMemberModel> {

    /**
     * Find a ProjectMemberModel identified by its UUID
     */
    fun findByUuid(uuid: UUID): ProjectMemberModel?

    /**
     * Return a ProjectMemberModel related to the given OrganizationMemberModel and ProjectModel
     */
    fun findByOrganizationMemberAndProject(organizationMember: OrganizationMemberModel, project: ProjectModel): ProjectMemberModel?

    /**
     * Search for ProjectMemberModel owned by the given project
     */
    fun searchByProject(
        project: ProjectModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectMemberModel>
}

data class SearchCriteria(
    val query: String?,
    val roles: Set<ProjectMemberRole>?,
    val orderField: OrderField?,
    val orderDirection: OrderDirection?,
)

enum class OrderField {
    NAME,
    EMAIL
}