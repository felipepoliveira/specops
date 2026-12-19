package io.felipepoliveira.specops.tests.unit.features.useraccount

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.UpdatePasswordDTO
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
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class UpdatePasswordTests @Autowired constructor(
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val passwordSafetyProvider: PasswordSafetyProvider,
    private val userAccountService: UserAccountService,
) : FunSpec({

    beforeEach {
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // arrange
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val dto = UpdatePasswordDTO(
            currentPassword = mockedUserAccountDAO.defaultMockedUsersPassword(),
            newPassword = "NewPasswords123!@"
        )

        // act
        val updatedUser = userAccountService.updatePassword(requester.uuid.toString(), dto)

        // assert
        passwordSafetyProvider.checkPassword(dto.newPassword, updatedUser.encryptedPassword) shouldBe true
    }

    test("Test if fails when given a wrong current password") {

        // arrange
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val dto = UpdatePasswordDTO(
            currentPassword = "WRONG",
            newPassword = "NewPasswords123!@"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePassword(requester.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test is fails on DTO validation error") {
        // arrange
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val dto = UpdatePasswordDTO(
            currentPassword = "",
            newPassword = ""
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePassword(requester.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("currentPassword")
        details.shouldContainKey("newPassword")
    }

    test("Test is fails on unsafe new password") {
        // arrange
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val dto = UpdatePasswordDTO(
            currentPassword = mockedUserAccountDAO.defaultMockedUsersPassword(),
            newPassword = "unsafe"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePassword(requester.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("newPassword")
    }

    test("Test is fails on current password = new password") {
        // arrange
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val dto = UpdatePasswordDTO(
            currentPassword = mockedUserAccountDAO.defaultMockedUsersPassword(),
            newPassword = mockedUserAccountDAO.defaultMockedUsersPassword()
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePassword(requester.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("currentPassword")
    }

    test("Test if fails when requester does not exist") {
        // arrange
        val dto = UpdatePasswordDTO(
            currentPassword = mockedUserAccountDAO.defaultMockedUsersPassword(),
            newPassword = "NewPasswords123!@"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePassword(UUID.randomUUID().toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

})