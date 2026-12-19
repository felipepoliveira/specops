package io.felipepoliveira.specops.tests.unit.features.useraccount

import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.SendEmailConfirmationMailDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.components.MockedMailDelivery
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class SendEmailConfirmationMailTests @Autowired constructor(
    val mockedMailDelivery: MockedMailDelivery,
    val mockedUserAccountDAO: MockedUserAccountDAO,
    val userAccountService: UserAccountService,
) : FunSpec({

    beforeEach {
        mockedMailDelivery.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test if email is successful") {

        // arrange
        val dto = SendEmailConfirmationMailDTO(
            email = "newaccount@email.com",
            language = SupportedLanguage.PT_BR
        )

        // act
        userAccountService.sendEmailConfirmationMail(dto)

        // assert
        mockedMailDelivery.sentMails shouldHaveSize 1
        mockedMailDelivery.sentMails.first().to shouldBe dto.email
    }

    test("Test if fails when email is wrong") {
        // arrange
        val dto = SendEmailConfirmationMailDTO(
            email = "not a email",
            language = SupportedLanguage.PT_BR
        )

        // act
        val e = shouldThrow<BusinessRuleException> { userAccountService.sendEmailConfirmationMail(dto) }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("email")
    }

    test("Test if fails when email is already taken") {
        // arrange
        val alreadyExistingUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(alreadyExistingUser)
        val dto = SendEmailConfirmationMailDTO(
            email = alreadyExistingUser.email,
            language = SupportedLanguage.PT_BR
        )

        // act
        val e = shouldThrow<BusinessRuleException> { userAccountService.sendEmailConfirmationMail(dto) }

        // assert
        e.error shouldBe BusinessRuleError.CONFLICT
        mockedMailDelivery.sentMails.shouldBeEmpty()
    }
})