package io.felipepoliveira.specops.tests.unit.features.useraccount

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.FindByEmailAndPasswordDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class FindByEmailAndPasswordTests @Autowired constructor(
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val userAccountService: UserAccountService,
) : FunSpec({

    beforeEach {
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val user1 = mockedUserAccountDAO.mockUserAccount1()
        val user2 = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(user1)
        mockedUserAccountDAO.addToContext(user2)

        // arrange
        val dto = FindByEmailAndPasswordDTO(
            email = user1.email,
            password = mockedUserAccountDAO.defaultMockedUsersPassword(),
        )

        // act
        val foundUser = userAccountService.findByEmailAndPassword(dto)

        // assert
        foundUser.uuid shouldBe user1.uuid
        foundUser.email shouldBe user1.email
    }

    test("Test if fails when there is no user account with the given e-mail") {
        // database context
        mockedUserAccountDAO.addToContext(mockedUserAccountDAO.mockUserAccount1())

        // arrange
        val dto = FindByEmailAndPasswordDTO(
            email = "doesnotexist@email.com",
            password = mockedUserAccountDAO.defaultMockedUsersPassword(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.findByEmailAndPassword(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the DTO has validation errors") {
        // database context
        mockedUserAccountDAO.addToContext(mockedUserAccountDAO.mockUserAccount1())

        // arrange
        val dto = FindByEmailAndPasswordDTO(
            email = "invalid-email",
            password = "",
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.findByEmailAndPassword(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("email")
        details.shouldContainKey("password")
    }

    test("Test if fails when the given password does not match") {
        // database context
        val user1 = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(user1)

        // arrange
        val dto = FindByEmailAndPasswordDTO(
            email = user1.email,
            password = "WrongPassword123!@",
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.findByEmailAndPassword(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
