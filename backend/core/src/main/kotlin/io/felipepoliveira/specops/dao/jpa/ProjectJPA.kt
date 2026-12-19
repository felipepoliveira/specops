package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.project.OrderField
import io.felipepoliveira.specops.features.project.ProjectDAO
import io.felipepoliveira.specops.features.project.ProjectModel
import io.felipepoliveira.specops.features.project.SearchCriteria
import io.felipepoliveira.specops.features.projectmember.ProjectMemberModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ProjectJPA : ProjectDAO, BaseJPA<Long, ProjectModel>() {
    override fun findByOrganizationAndName(
        organization: OrganizationModel,
        name: String
    ): ProjectModel? {
        return query("p")
            .where("p.organization.id").isEquals(organization.id)
            .and("p.name").isEquals(name)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun findByUuid(uuid: UUID): ProjectModel? {
        return query("p")
            .where("p.uuid").isEquals(uuid)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun searchByOrganization(
        organization: OrganizationModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel> {
        return paginatedQuery(paginationSearchParams) {
            val query = query("p")
            val criteria = query.where("p.organization.id").isEquals(organization.id)

            // add custom search criteria
            if (!searchCriteria.query.isNullOrEmpty()) {
                    criteria.and("p.name").startsWith(searchCriteria.query)
            }

            // add order criteria
            query.orderBy(
                field =  when(searchCriteria.orderField) {
                    OrderField.NAME, null -> "p.name"
                },
                direction = searchCriteria.orderDirection ?: OrderDirection.ASC,
            )

            query
        }
    }

    override fun searchByMembership(
        member: OrganizationMemberModel,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel> {
        return paginatedQuery(paginationSearchParams) {
            val query = query("p")
            query.join("p.members", "m")

            //  return only projects where the given organization member is on
            val criteria = query.where("m.id").isEquals(member.id)

            // add custom search criteria
            if (!searchCriteria.query.isNullOrEmpty()) {
                criteria.and("p.name").startsWith(searchCriteria.query)
            }

            // add order
            query.orderBy(
                field = when(searchCriteria.orderField) {
                    OrderField.NAME, null -> "p.name"
                },
                direction = searchCriteria.orderDirection ?: OrderDirection.ASC,
            )

            query
        }
    }

    override fun entityName(): String = ProjectModel::class.java.name

}