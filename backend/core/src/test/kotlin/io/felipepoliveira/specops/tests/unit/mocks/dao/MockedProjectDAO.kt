package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.project.ProjectDAO
import io.felipepoliveira.specops.features.project.ProjectModel
import io.felipepoliveira.specops.features.project.SearchCriteria
import io.felipepoliveira.specops.tests.ext.toPaginationResult
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class MockedProjectDAO : ProjectDAO, BaseMockedDAO<Long, ProjectModel>() {
    override fun findByOrganizationAndName(
        organization: OrganizationModel,
        name: String
    ): ProjectModel? {
        return database.find { it.organization.id == organization.id && it.name.equals(name, true) }
    }

    override fun findByUuid(uuid: UUID): ProjectModel? {
        return database.find { d -> d.uuid == uuid }
    }

    override fun searchByOrganization(
        organization: OrganizationModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel> {
        return database.filter { d -> d.organization.id == organization.id }
            .sortedBy { it.name }
            .toPaginationResult(paginationSearchParams)
    }

    override fun searchByMembership(
        member: OrganizationMemberModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel> {
        return database.filter { d -> d.members.any { it.member.id == member.id } }
            .toPaginationResult(paginationSearchParams)
    }

    override fun removeFromContext(o: ProjectModel) {
        database.removeIf { d -> d.id == o.id }
    }
}
