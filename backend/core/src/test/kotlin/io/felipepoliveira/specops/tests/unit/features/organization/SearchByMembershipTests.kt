package io.felipepoliveira.specops.tests.unit.features.organization

import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organization.SearchCriteria
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class SearchByMembershipTests @Autowired constructor(
    val mockedOrganizationDAO: MockedOrganizationDAO,
    val mockedOrganizationMemberDAO: MockedOrganizationMemberDAO,
    val mockedUserAccountDAO: MockedUserAccountDAO,
    val organizationService: OrganizationService,
) : FunSpec({

    val paginationParams = PaginationSearchParams(page = 1, itemsPerPage = 30)

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test if lists only organizations where the requester is a member") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization1 = mockedOrganizationDAO.mockOrganization1()
        organization1.members.add(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationDAO.addToContext(organization1)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization2())
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization3())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val result = organizationService.searchByMembership(requester.uuid, criteria, paginationParams)

        // assert
        result.data().map { it.name }.shouldContainExactly("Organization 1")
        result.count().totalItems shouldBe 1
    }

    test("Test if filters organizations by name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization1 = mockedOrganizationDAO.mockOrganization1()
        organization1.members.add(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationDAO.addToContext(organization1)

        // arrange
        val criteria = SearchCriteria(query = "Other", orderField = null, orderDirection = null)

        // act
        val result = organizationService.searchByMembership(requester.uuid, criteria, paginationParams)

        // assert
        result.data().shouldBeEmpty()
    }

    test("Test if fails when the requester does not exist") {
        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.searchByMembership(UUID.randomUUID(), criteria, paginationParams)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
