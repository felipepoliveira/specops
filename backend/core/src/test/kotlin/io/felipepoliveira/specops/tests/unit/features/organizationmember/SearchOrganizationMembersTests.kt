package io.felipepoliveira.specops.tests.unit.features.organizationmember

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmember.OrderField
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberService
import io.felipepoliveira.specops.features.organizationmember.SearchCriteria
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class SearchOrganizationMembersTests @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedOrganizationMemberDAO: MockedOrganizationMemberDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val organizationMemberService: OrganizationMemberService,
) : FunSpec({

    val paginationParams = PaginationSearchParams(page = 1, itemsPerPage = 30)

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val result = organizationMemberService.searchOrganizationMembers(
            requester.uuid, organization.uuid, criteria, paginationParams
        )

        // assert
        result.data().map { it.user.name }.shouldContainExactly("User Account2", "User Account3")
        result.count().totalItems shouldBe 2
    }

    test("Test if a member with the ORGANIZATION_MEMBERS_WRITE role can list the members") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val result = organizationMemberService.searchOrganizationMembers(
            requester.uuid, organization.uuid, criteria, paginationParams
        )

        // assert
        result.count().totalItems shouldBe 2
    }

    test("Test if filters members by e-mail") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // arrange
        val criteria = SearchCriteria(query = "useraccount3", orderField = null, orderDirection = null)

        // act
        val result = organizationMemberService.searchOrganizationMembers(
            requester.uuid, organization.uuid, criteria, paginationParams
        )

        // assert
        result.data().map { it.user.email }.shouldContainExactly("useraccount3@email.com")
    }

    test("Test if orders members by e-mail in descending direction") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = OrderField.EMAIL, orderDirection = OrderDirection.DESC)

        // act
        val result = organizationMemberService.searchOrganizationMembers(
            requester.uuid, organization.uuid, criteria, paginationParams
        )

        // assert
        result.data().map { it.user.email }.shouldContainExactly("useraccount3@email.com", "useraccount2@email.com")
    }

    test("Test if fails when the requester is a member without the ORGANIZATION_MEMBERS_WRITE role") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.searchOrganizationMembers(
                requester.uuid, organization.uuid, criteria, paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when the requester is not the owner nor a member of the organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.searchOrganizationMembers(
                requester.uuid, organization.uuid, criteria, paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when the organization does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.searchOrganizationMembers(
                requester.uuid, UUID.randomUUID(), criteria, paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the requester does not exist") {
        // database context
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.searchOrganizationMembers(
                UUID.randomUUID(), organization.uuid, criteria, paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
