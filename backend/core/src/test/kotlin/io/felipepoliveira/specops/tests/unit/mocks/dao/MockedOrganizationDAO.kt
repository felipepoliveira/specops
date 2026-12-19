package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.organization.OrderField
import io.felipepoliveira.specops.features.organization.OrganizationDAO
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organization.SearchCriteria
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.tests.ext.andOrderDirection
import io.felipepoliveira.specops.tests.ext.toPaginationResult
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
class MockedOrganizationDAO @Autowired constructor(
    private val mockedUserAccountDAO: MockedUserAccountDAO,
) : OrganizationDAO, BaseMockedDAO<Long, OrganizationModel>() {

    fun mockOrganization1() = OrganizationModel(
        createdAt = Instant.now(),
        id = 1,
        name = "Organization 1",
        owner = mockedUserAccountDAO.mockUserAccount1(),
        uuid = UUID.fromString("5f9b4077-d345-4217-9104-e0c90c7414bd")
    )

    fun mockOrganization2() = OrganizationModel(
        createdAt = Instant.now(),
        id = 2,
        name = "Organization 2",
        owner = mockedUserAccountDAO.mockUserAccount1(),
        uuid = UUID.fromString("b7d2e4f6-1a3c-4b5d-8e9f-0a1b2c3d4e5f")
    )

    /**
     * Organization owned by `MockedUserAccountDAO.mockUserAccount2()`
     */
    fun mockOrganization3() = OrganizationModel(
        createdAt = Instant.now(),
        id = 3,
        name = "Organization 3",
        owner = mockedUserAccountDAO.mockUserAccount2(),
        uuid = UUID.fromString("c9e8d7f6-5a4b-4c3d-9e2f-1a0b9c8d7e6f")
    )

    /**
     * Create `count` organizations owned by the given owner, with fixed ids, UUIDs and names starting from
     * "Owned Organization 1"
     */
    fun mockOrganizationsOwnedBy(owner: UserAccountModel, count: Int) = (1..count).map { i ->
        OrganizationModel(
            createdAt = Instant.now(),
            id = 1000L + i,
            name = "Owned Organization $i",
            owner = owner,
            uuid = UUID.fromString("00000000-0000-4000-8000-%012d".format(1000 + i))
        )
    }

    override fun countByOwner(owner: UserAccountModel): Long {
        return database.count { d -> d.owner.id == owner.id }.toLong()
    }

    override fun findByUuid(uuid: UUID): OrganizationModel? {
        return database.find { d -> d.uuid == uuid }
    }

    override fun findByOwnerAndName(
        owner: UserAccountModel,
        name: String
    ): OrganizationModel? {
        return database.find { d -> d.owner.id == owner.id && d.name == name }
    }

    override fun searchByOwner(
        owner: UserAccountModel,
        criteria: SearchCriteria,
        paginationParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel> {
        return database.filter { d ->
            d.owner.id == owner.id &&
            (criteria.query == null || d.name.startsWith(criteria.query, ignoreCase = true))
        }
            .sortedBy {
                when (criteria.orderField) {
                    OrderField.NAME -> it.name
                    null -> it.name
                }
            }
            .andOrderDirection(criteria.orderDirection)
            .toPaginationResult(paginationParams)
    }

    override fun searchByMember(
        member: UserAccountModel,
        criteria: SearchCriteria,
        paginationParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel> {
        return database.filter { d ->
            d.members.any { m -> m.user.id == member.id } &&
            (criteria.query == null || d.name.startsWith(criteria.query, ignoreCase = true))
        }
            .sortedBy {
                when (criteria.orderField) {
                    OrderField.NAME -> it.name
                    null -> it.name
                }
            }
            .andOrderDirection(criteria.orderDirection)
            .toPaginationResult(paginationParams)
    }

    override fun removeFromContext(o: OrganizationModel) {
        database.removeIf { d -> d.id == o.id}
    }
}