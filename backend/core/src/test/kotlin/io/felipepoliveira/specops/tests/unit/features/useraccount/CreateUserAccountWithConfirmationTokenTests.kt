package io.felipepoliveira.specops.tests.unit.features.useraccount

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.CreateUserAccountWithConfirmationTokenDTO
import io.felipepoliveira.specops.features.useraccount.dto.SendEmailConfirmationMailDTO
import io.felipepoliveira.specops.features.useraccount.security.EmailConfirmationTokenProvider
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.time.Instant
import java.time.temporal.ChronoUnit

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class CreateUserAccountWithConfirmationTokenTests @Autowired constructor(
    val emailConfirmationTokenProvider: EmailConfirmationTokenProvider,
    val mockedUserAccountDAO: MockedUserAccountDAO,
    val passwordSafetyProvider: PasswordSafetyProvider,
    val userAccountService: UserAccountService,
) : FunSpec({

    beforeEach { mockedUserAccountDAO.clearContext() }

    test("Test if user account is created") {
        // arrange
        val verificationCode = "AB12CD34"
        val expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        val issuedToken = emailConfirmationTokenProvider.generate(
            "email@email.com", verificationCode, expiresAt
        )
        val dto = CreateUserAccountWithConfirmationTokenDTO(
            name = "new account name",
            password = "Senha123!#",
            preferredLanguage = SupportedLanguage.PT_BR,
            token = issuedToken.token,
            verificationCode,
        )

        // act
        val createdUser = userAccountService.createUserAccountWithConfirmationToken(dto)

        // assert
        createdUser.email shouldBe issuedToken.payload.email
        createdUser.createdAt.shouldNotBeNull()
        passwordSafetyProvider.checkPassword(dto.password, createdUser.encryptedPassword) shouldBe true
        createdUser.name shouldBe dto.name
        createdUser.preferredLanguage shouldBe dto.preferredLanguage
        createdUser.uuid.shouldNotBeNull()
    }

    test("Test if fails when verification code does not match") {
        // arrange
        val verificationCode = "AB12CD34"
        val expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        val issuedToken = emailConfirmationTokenProvider.generate(
            "email@email.com", verificationCode, expiresAt
        )
        val dto = CreateUserAccountWithConfirmationTokenDTO(
            name = "new account name",
            password = "Senha123!#",
            preferredLanguage = SupportedLanguage.PT_BR,
            token = issuedToken.token,
            "DOES NOT MATCH",
        )

        // act
        val e = shouldThrow<BusinessRuleException> {  userAccountService.createUserAccountWithConfirmationToken(dto) }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when DTO data is incorrect") {
        // arrange
        val verificationCode = "AB12CD34"
        val expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        val issuedToken = emailConfirmationTokenProvider.generate(
            "email@email.com", verificationCode, expiresAt
        )
        val dto = CreateUserAccountWithConfirmationTokenDTO(
            name = "",
            password = "",
            preferredLanguage = SupportedLanguage.PT_BR,
            token = "",
            verificationCode = "",
        )

        // act
        val e = shouldThrow<BusinessRuleException> {  userAccountService.createUserAccountWithConfirmationToken(dto) }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
        details.shouldContainKey("password")
        details.shouldContainKey("token")
        details.shouldContainKey("verificationCode")
    }

    test("Test if fails if email is already taken") {
        // include user on context
        val mockedUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(mockedUser)

        // arrange
        val verificationCode = "AB12CD34"
        val expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        val issuedToken = emailConfirmationTokenProvider.generate(
            mockedUser.email, verificationCode, expiresAt
        )
        val dto = CreateUserAccountWithConfirmationTokenDTO(
            name = "new account name",
            password = "Senha123!#",
            preferredLanguage = SupportedLanguage.PT_BR,
            token = issuedToken.token,
            verificationCode,
        )

        // act
        val e = shouldThrow<BusinessRuleException> {  userAccountService.createUserAccountWithConfirmationToken(dto) }

        // assert
        e.error shouldBe BusinessRuleError.CONFLICT
    }

    test("Test if fails when password is unsafe") {
        // arrange
        val verificationCode = "AB12CD34"
        val expiresAt = Instant.now().plus(1, ChronoUnit.DAYS)
        val issuedToken = emailConfirmationTokenProvider.generate(
            "email@email.com", verificationCode, expiresAt
        )
        val dto = CreateUserAccountWithConfirmationTokenDTO(
            name = "new account name",
            password = "unsafe",
            preferredLanguage = SupportedLanguage.PT_BR,
            token = issuedToken.token,
            verificationCode,
        )

        // act
        val e = shouldThrow<BusinessRuleException> {  userAccountService.createUserAccountWithConfirmationToken(dto) }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("password")
    }

    test("Test if fails when token is invalid") {
        // arrange
        val dto = CreateUserAccountWithConfirmationTokenDTO(
            name = "new account name",
            password = "Senha123!#",
            preferredLanguage = SupportedLanguage.PT_BR,
            token = "INVALID TOKEN",
            verificationCode = "AB12CD34",
        )

        // act
        val e = shouldThrow<BusinessRuleException> {  userAccountService.createUserAccountWithConfirmationToken(dto) }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }
})