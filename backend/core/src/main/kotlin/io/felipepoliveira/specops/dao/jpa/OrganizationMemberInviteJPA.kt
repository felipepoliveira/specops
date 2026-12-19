package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmemberinvite.OrderField
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteDAO
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteModel
import io.felipepoliveira.specops.features.organizationmemberinvite.SearchCriteria
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class OrganizationMemberInviteJPA : OrganizationMemberInviteDAO, BaseJPA<Long, OrganizationMemberInviteModel>() {

    override fun findByOrganizationAndEmail(
        organization: OrganizationModel,
        email: String
    ): OrganizationMemberInviteModel? {
        return query("i")
            .where("i.organization.id").isEquals(organization.id)
            .and("i.email").isEquals(email)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun findByUuid(uuid: UUID): OrganizationMemberInviteModel? {
        return query("i")
            .where("i.uuid").isEquals(uuid)
            .build().prepareQuery()
            .fetchFirst()
    }

    override fun search(
        organization: OrganizationModel,
        searchCriteria: SearchCriteria,
        pagination: PaginationSearchParams
    ): PaginationResult<OrganizationMemberInviteModel> {
        return paginatedQuery(pagination) {
            val query = query("i")
            val criteria = query.where("i.organization.id").isEquals(organization.id)

            if (!searchCriteria.query.isNullOrBlank()) {
                criteria.and("i.email").startsWith(searchCriteria.query)
            }

            query.orderBy(
                field = when(searchCriteria.orderField) {
                    OrderField.EMAIL -> "i.email"
                    OrderField.EXPIRES_AT, null -> "i.expiresAt"
                },
                direction = searchCriteria.orderDirection ?: OrderDirection.DESC
            )
        }
    }

    override fun entityName(): String = OrganizationMemberInviteModel::class.java.name

}
