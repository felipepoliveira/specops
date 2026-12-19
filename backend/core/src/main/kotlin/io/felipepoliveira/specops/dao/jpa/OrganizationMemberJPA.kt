package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrderField
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberDAO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.organizationmember.SearchCriteria
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class OrganizationMemberJPA : OrganizationMemberDAO, BaseJPA<Long, OrganizationMemberModel>(){
    override fun findByOrganizationAndUser(
        organization: OrganizationModel,
        user: UserAccountModel
    ): OrganizationMemberModel? {
        return query("om")
            .where("om.organization.id").isEquals(organization.id)
            .and("om.user.id").isEquals(user.id)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun findByUuid(uuid: UUID): OrganizationMemberModel? {
        return query("pm").where("pm.uuid").isEquals(uuid).build().prepareQuery().fetchFirst()
    }

    override fun search(
        organization: OrganizationModel,
        search: SearchCriteria,
        pagination: PaginationSearchParams
    ): PaginationResult<OrganizationMemberModel> {
        return paginatedQuery(pagination) {
            // filter by the organization id
            val query = query("om")
            query.join("om.user", "user")
            val criteria = query.where("om.organization.id").isEquals(organization.id)

            // add custom user filter
            if (!search.query.isNullOrEmpty()) {
                criteria
                    .openConditionGroup(WhereConnector.AND, "user.email").startsWith(search.query)
                    .or("user.name").startsWith(search.query)
                    .closeConditionGroup()
            }

            // set order
            query.orderBy(
                field = when (search.orderField) {
                    OrderField.EMAIL -> "user.email"
                    OrderField.NAME, null -> "user.name"
                },
                direction = search.orderDirection ?: OrderDirection.ASC
            )

            // return the query
            query
        }
    }

    override fun entityName() = OrganizationMemberModel::class.java.name

}