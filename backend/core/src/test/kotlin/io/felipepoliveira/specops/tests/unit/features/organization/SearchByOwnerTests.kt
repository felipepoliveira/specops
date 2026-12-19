package io.felipepoliveira.specops.tests.unit.features.organization

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrderField
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organization.SearchCriteria
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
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
class SearchByOwnerTests @Autowired constructor(
    val mockedOrganizationDAO: MockedOrganizationDAO,
    val mockedUserAccountDAO: MockedUserAccountDAO,
    val organizationService: OrganizationService,
) : FunSpec({

    val paginationParams = PaginationSearchParams(page = 1, itemsPerPage = 30)

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test if lists only organizations owned by the requester") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedUserAccountDAO.addToContext(mockedUserAccountDAO.mockUserAccount2())
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization2())
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization3())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val result = organizationService.searchByOwner(requester.uuid, criteria, paginationParams)

        // assert
        val data = result.data()
        data.map { it.name }.shouldContainExactly("Organization 1", "Organization 2")
        data.forEach { it.owner.id shouldBe requester.id }
        result.count().totalItems shouldBe 2
    }

    test("Test if filters organizations by name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization2())

        // arrange
        val criteria = SearchCriteria(query = "organization 2", orderField = null, orderDirection = null)

        // act
        val result = organizationService.searchByOwner(requester.uuid, criteria, paginationParams)

        // assert
        val data = result.data()
        data.map { it.name }.shouldContainExactly("Organization 2")
    }

    test("Test if orders organizations by name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization2())

        // arrange
        val criteria = SearchCriteria(
            query = null,
            orderField = OrderField.NAME,
            orderDirection = OrderDirection.DESC
        )

        // act
        val result = organizationService.searchByOwner(requester.uuid, criteria, paginationParams)

        // assert
        val data = result.data()
        data.map { it.name }.shouldContainExactly("Organization 2", "Organization 1")
    }

    test("Test if returns empty when requester owns no organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val result = organizationService.searchByOwner(requester.uuid, criteria, paginationParams)

        // assert
        result.data().shouldBeEmpty()
    }

    test("Test if limits items per page to 30 when a greater value is requested") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.mockOrganizationsOwnedBy(requester, 31).forEach { mockedOrganizationDAO.addToContext(it) }

        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)
        val greaterPaginationParams = PaginationSearchParams(page = 1, itemsPerPage = 31)

        // act
        val result = organizationService.searchByOwner(requester.uuid, criteria, greaterPaginationParams)

        // assert
        result.data().size shouldBe 30
        result.count().itemsPerPage shouldBe 30
        result.count().totalItems shouldBe 31
        result.count().totalPages shouldBe 2
    }

    test("Test if fails when requester does not exist") {
        // arrange
        val criteria = SearchCriteria(query = null, orderField = null, orderDirection = null)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.searchByOwner(UUID.randomUUID(), criteria, paginationParams)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
