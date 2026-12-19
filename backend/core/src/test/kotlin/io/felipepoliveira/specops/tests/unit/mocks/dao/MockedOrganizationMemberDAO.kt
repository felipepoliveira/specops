package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrderField
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberDAO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.organizationmember.SearchCriteria
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.tests.ext.andOrderDirection
import io.felipepoliveira.specops.tests.ext.toPaginationResult
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
class MockedOrganizationMemberDAO @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
) : OrganizationMemberDAO, BaseMockedDAO<Long, OrganizationMemberModel>() {

    /**
     * `MockedUserAccountDAO.mockUserAccount2()` as a member of `MockedOrganizationDAO.mockOrganization1()` with the
     * ORGANIZATION_MEMBERS_WRITE role
     */
    fun mockOrganizationMember1() = OrganizationMemberModel(
        createdAt = Instant.now(),
        id = 1,
        organization = mockedOrganizationDAO.mockOrganization1(),
        roles = setOf(OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE),
        user = mockedUserAccountDAO.mockUserAccount2(),
        uuid = UUID.fromString("1e2d3c4b-5a69-4788-9a0b-1c2d3e4f5a6b"),
    )

    /**
     * `MockedUserAccountDAO.mockUserAccount3()` as a member of `MockedOrganizationDAO.mockOrganization1()` without
     * roles
     */
    fun mockOrganizationMember2() = OrganizationMemberModel(
        createdAt = Instant.now(),
        id = 2,
        organization = mockedOrganizationDAO.mockOrganization1(),
        roles = setOf(),
        user = mockedUserAccountDAO.mockUserAccount3(),
        uuid = UUID.fromString("2f3e4d5c-6b7a-4899-8b1c-2d3e4f5a6b7c"),
    )

    /**
     * Return all members in the mocked database context
     */
    fun all(): List<OrganizationMemberModel> = database.toList()

    override fun findByOrganizationAndUser(
        organization: OrganizationModel,
        user: UserAccountModel
    ): OrganizationMemberModel? {
        return database.find { d -> d.organization.id == organization.id && d.user.id == user.id }
    }

    override fun findByUuid(uuid: UUID): OrganizationMemberModel? {
        return database.find { d -> d.uuid == uuid }
    }

    override fun search(
        organization: OrganizationModel,
        search: SearchCriteria,
        pagination: PaginationSearchParams
    ): PaginationResult<OrganizationMemberModel> {
        return database.filter { d ->
            d.organization.id == organization.id &&
            (search.query == null ||
                d.user.name.startsWith(search.query, ignoreCase = true) ||
                d.user.email.startsWith(search.query, ignoreCase = true))
        }
            .sortedBy {
                when (search.orderField) {
                    OrderField.EMAIL -> it.user.email
                    OrderField.NAME -> it.user.name
                    null -> it.user.name
                }
            }
            .andOrderDirection(search.orderDirection)
            .toPaginationResult(pagination)
    }

    override fun removeFromContext(o: OrganizationMemberModel) {
        database.removeIf { d -> d.id == o.id }
    }
}
