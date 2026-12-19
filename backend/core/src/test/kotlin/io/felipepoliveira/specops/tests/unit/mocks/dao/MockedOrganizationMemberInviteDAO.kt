package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.organizationmemberinvite.OrderField
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteDAO
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteModel
import io.felipepoliveira.specops.features.organizationmemberinvite.SearchCriteria
import io.felipepoliveira.specops.tests.ext.andOrderDirection
import io.felipepoliveira.specops.tests.ext.toPaginationResult
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Repository
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Repository
class MockedOrganizationMemberInviteDAO @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
) : OrganizationMemberInviteDAO, BaseMockedDAO<Long, OrganizationMemberInviteModel>() {

    /**
     * Invite to `MockedOrganizationDAO.mockOrganization1()` sent by its owner (`MockedUserAccountDAO.mockUserAccount1()`)
     * to `MockedUserAccountDAO.mockUserAccount2()` e-mail with the ORGANIZATION_MEMBERS_WRITE role
     */
    fun mockOrganizationMemberInvite1(): OrganizationMemberInviteModel {
        val createdAt = Instant.now()
        return OrganizationMemberInviteModel(
            createdAt = createdAt,
            email = mockedUserAccountDAO.mockUserAccount2().email,
            expiresAt = createdAt.plus(Duration.ofDays(7)),
            id = 1,
            organization = mockedOrganizationDAO.mockOrganization1(),
            roles = setOf(OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE),
            sentBy = mockedUserAccountDAO.mockUserAccount1(),
            uuid = UUID.fromString("6a0c2e4d-8b1f-4c3a-9d5e-7f6a8b9c0d1e"),
        )
    }

    /**
     * Invite to `MockedOrganizationDAO.mockOrganization1()` sent by its owner (`MockedUserAccountDAO.mockUserAccount1()`)
     * to `MockedUserAccountDAO.mockUserAccount3()` e-mail without roles
     */
    fun mockOrganizationMemberInvite2(): OrganizationMemberInviteModel {
        val createdAt = Instant.now()
        return OrganizationMemberInviteModel(
            createdAt = createdAt,
            email = mockedUserAccountDAO.mockUserAccount3().email,
            expiresAt = createdAt.plus(Duration.ofDays(7)),
            id = 2,
            organization = mockedOrganizationDAO.mockOrganization1(),
            roles = setOf(),
            sentBy = mockedUserAccountDAO.mockUserAccount1(),
            uuid = UUID.fromString("7b1d3f5e-9c2a-4d4b-8e6f-8a7b9c0d1e2f"),
        )
    }

    /**
     * Return all invites in the mocked database context
     */
    fun all(): List<OrganizationMemberInviteModel> = database.toList()

    override fun findByOrganizationAndEmail(
        organization: OrganizationModel,
        email: String
    ): OrganizationMemberInviteModel? {
        return database.find { d -> d.organization?.id == organization.id && d.email == email }
    }

    override fun findByUuid(uuid: UUID): OrganizationMemberInviteModel? {
        return database.find { d -> d.uuid == uuid }
    }

    override fun search(
        organization: OrganizationModel,
        searchCriteria: SearchCriteria,
        pagination: PaginationSearchParams
    ): PaginationResult<OrganizationMemberInviteModel> {
        return database.filter { d ->
            d.organization?.id == organization.id &&
            (searchCriteria.query == null || d.email.startsWith(searchCriteria.query, ignoreCase = true))
        }
            .sortedBy {
                when (searchCriteria.orderField) {
                    OrderField.EMAIL -> it.email
                    OrderField.EXPIRES_AT -> it.expiresAt.toString()
                    null -> it.email
                }
            }
            .andOrderDirection(searchCriteria.orderDirection)
            .toPaginationResult(pagination)
    }

    override fun removeFromContext(o: OrganizationMemberInviteModel) {
        database.removeIf { d -> d.id == o.id }
    }
}
