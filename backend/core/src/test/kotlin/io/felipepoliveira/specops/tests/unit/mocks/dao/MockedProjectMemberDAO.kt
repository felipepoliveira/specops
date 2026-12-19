package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.project.ProjectModel
import io.felipepoliveira.specops.features.projectmember.ProjectMemberDAO
import io.felipepoliveira.specops.features.projectmember.ProjectMemberModel
import io.felipepoliveira.specops.features.projectmember.SearchCriteria
import io.felipepoliveira.specops.tests.ext.toPaginationResult
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class MockedProjectMemberDAO : ProjectMemberDAO, BaseMockedDAO<Long, ProjectMemberModel>() {

    override fun findByUuid(uuid: UUID): ProjectMemberModel? {
        return database.find { d -> d.uuid == uuid }
    }

    override fun findByOrganizationMemberAndProject(
        organizationMember: OrganizationMemberModel,
        project: ProjectModel
    ): ProjectMemberModel? {
        return database.find { d -> d.member.id == organizationMember.id && d.project.id == project.id }
    }

    override fun searchByProject(
        project: ProjectModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectMemberModel> {
        return database.filter { d -> d.project.id == project.id }
            .toPaginationResult(paginationSearchParams)
    }

    override fun removeFromContext(o: ProjectMemberModel) {
        database.removeIf { d -> d.id == o.id }
    }
}
