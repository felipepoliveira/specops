package io.felipepoliveira.specops.tests.unit.features.auth

import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.auth.RefreshTokenService
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedRefreshTokenDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class FindByUserTests @Autowired constructor(
    private val mockedRefreshTokenDAO: MockedRefreshTokenDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val refreshTokenService: RefreshTokenService,
) : FunSpec({

    val paginationParams = PaginationSearchParams(page = 1, itemsPerPage = RefreshTokenService.PAGINATION_LIMIT)

    beforeEach {
        mockedRefreshTokenDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test if lists only refresh tokens owned by the requester") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedUserAccountDAO.addToContext(mockedUserAccountDAO.mockUserAccount2())
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockRefreshToken1())
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockRefreshToken2())
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockRefreshToken3())

        // act
        val result = refreshTokenService.findByUser(requester.uuid, paginationParams)

        // assert
        val data = result.data()
        data.map { it.id }.shouldContainExactlyInAnyOrder(1L, 2L)
        data.forEach { it.user.id shouldBe requester.id }
        result.count().totalItems shouldBe 2
    }

    test("Test if paginates the refresh tokens") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockRefreshToken1())
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockRefreshToken2())

        // arrange
        val secondPage = PaginationSearchParams(page = 2, itemsPerPage = 1)

        // act
        val result = refreshTokenService.findByUser(requester.uuid, secondPage)

        // assert
        result.data().map { it.id }.shouldContainExactly(2L)
        result.count().totalItems shouldBe 2
        result.count().totalPages shouldBe 2
    }

    test("Test if returns empty when requester has no refresh tokens") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockRefreshToken1())

        // act
        val result = refreshTokenService.findByUser(requester.uuid, paginationParams)

        // assert
        result.data().shouldBeEmpty()
        result.count().totalItems shouldBe 0
    }

    test("Test if fails when requester does not exist") {
        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.findByUser(UUID.randomUUID(), paginationParams)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
