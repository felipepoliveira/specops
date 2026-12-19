package io.felipepoliveira.specops.tests.unit.features.organizationmemberinvite

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmemberinvite.OrderField
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteService
import io.felipepoliveira.specops.features.organizationmemberinvite.SearchCriteria
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberInviteDAO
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
class SearchTests @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedOrganizationMemberDAO: MockedOrganizationMemberDAO,
    private val mockedOrganizationMemberInviteDAO: MockedOrganizationMemberInviteDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val organizationMemberInviteService: OrganizationMemberInviteService,
) : FunSpec({

    val paginationParams = PaginationSearchParams(page = 1, itemsPerPage = 30)

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberDAO.clearContext()
        mockedOrganizationMemberInviteDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1())
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite2())

        // act
        val result = organizationMemberInviteService.search(
            requester.uuid, organization.uuid, SearchCriteria(), paginationParams
        )

        // assert
        result.data().map { it.email }.shouldContainExactly("useraccount2@email.com", "useraccount3@email.com")
        result.count().totalItems shouldBe 2
    }

    test("Test if a member with the ORGANIZATION_MEMBERS_WRITE role can list the invites") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite2())

        // act
        val result = organizationMemberInviteService.search(
            requester.uuid, organization.uuid, SearchCriteria(), paginationParams
        )

        // assert
        result.count().totalItems shouldBe 1
    }

    test("Test if filters invites by e-mail") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1())
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite2())

        // arrange
        val criteria = SearchCriteria(query = "useraccount3")

        // act
        val result = organizationMemberInviteService.search(
            requester.uuid, organization.uuid, criteria, paginationParams
        )

        // assert
        result.data().map { it.email }.shouldContainExactly("useraccount3@email.com")
    }

    test("Test if orders invites by e-mail in descending direction") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1())
        mockedOrganizationMemberInviteDAO.addToContext(mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite2())

        // arrange
        val criteria = SearchCriteria(orderField = OrderField.EMAIL, orderDirection = OrderDirection.DESC)

        // act
        val result = organizationMemberInviteService.search(
            requester.uuid, organization.uuid, criteria, paginationParams
        )

        // assert
        result.data().map { it.email }.shouldContainExactly("useraccount3@email.com", "useraccount2@email.com")
    }

    test("Test if fails when the requester is a member without the ORGANIZATION_MEMBERS_WRITE role") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.search(
                requester.uuid, organization.uuid, SearchCriteria(), paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when the organization does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.search(
                requester.uuid, UUID.randomUUID(), SearchCriteria(), paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the requester does not exist") {
        // database context
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.search(
                UUID.randomUUID(), organization.uuid, SearchCriteria(), paginationParams
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
