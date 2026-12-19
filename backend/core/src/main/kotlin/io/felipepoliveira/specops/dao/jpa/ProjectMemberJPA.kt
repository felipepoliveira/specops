package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.project.ProjectModel
import io.felipepoliveira.specops.features.projectmember.OrderField
import io.felipepoliveira.specops.features.projectmember.ProjectMemberDAO
import io.felipepoliveira.specops.features.projectmember.ProjectMemberModel
import io.felipepoliveira.specops.features.projectmember.SearchCriteria
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ProjectMemberJPA : ProjectMemberDAO, BaseJPA<Long, ProjectMemberModel>() {
    override fun findByUuid(uuid: UUID): ProjectMemberModel? {
        TODO("Not yet implemented")
    }

    override fun findByOrganizationMemberAndProject(
        organizationMember: OrganizationMemberModel,
        project: ProjectModel
    ): ProjectMemberModel? {
        return query("pm")
            .where("pm.member.id").isEquals(organizationMember.id)
            .and("pm.project.id").isEquals(project.id)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun searchByProject(
        project: ProjectModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectMemberModel> {
        return paginatedQuery(paginationSearchParams) {
            val query = query("pm")
            val criteria = query.where("pm.project.id").isEquals(project.id)

            // adding query criteria
            if (!searchCriteria.query.isNullOrBlank()) {
                criteria.openConditionGroup(WhereConnector.AND, "pm.member.user.name").startsWith(searchCriteria.query)
                    .or("pm.member.user.email").startsWith(searchCriteria.query)
                    .closeConditionGroup()
            }

            // adding 'roles' criteria
            if (!searchCriteria.roles.isNullOrEmpty()) {
                criteria.and("pm.roles").isIn(searchCriteria.roles)
            }

            // adding order
            query.orderBy(
                field = when(searchCriteria.orderField) {
                    OrderField.EMAIL -> "pm.member.user.email"
                    OrderField.NAME, null -> "pm.member.user.name"
                },
                direction = searchCriteria.orderDirection ?: OrderDirection.ASC
            )

            query
        }
    }

    override fun entityName(): String {
        TODO("Not yet implemented")
    }
}