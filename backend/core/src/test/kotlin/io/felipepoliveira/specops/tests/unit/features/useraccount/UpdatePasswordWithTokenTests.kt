package io.felipepoliveira.specops.tests.unit.features.useraccount

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.Statics
import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.useraccount.UpdatePasswordWithTokenDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.SendPasswordResetMailDTO
import io.felipepoliveira.specops.features.useraccount.security.PasswordResetTokenProvider
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.components.MockedMailDelivery
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.collections.shouldHaveSize
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class UpdatePasswordWithTokenTests @Autowired constructor(
    private val contextualBeans: ContextualBeans,
    private val mockedMailDelivery: MockedMailDelivery,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val passwordResetTokenProvider: PasswordResetTokenProvider,
    private val passwordSafetyProvider: PasswordSafetyProvider,
    private val userAccountService: UserAccountService,
) : FunSpec({

    beforeEach {
        mockedMailDelivery.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success using the token sent by the password reset mail") {
        // database context
        val targetUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(targetUser)

        // arrange
        userAccountService.sendPasswordResetMail(
            SendPasswordResetMailDTO(email = targetUser.email, language = SupportedLanguage.PT_BR)
        )
        mockedMailDelivery.sentMails shouldHaveSize 1
        val mailContent = mockedMailDelivery.sentMails.first().content.content.toString(StandardCharsets.UTF_8)
        val token = Regex("""/password-reset\?token=([A-Za-z0-9_\-.]+)""").find(mailContent)
            .shouldNotBeNull()
            .groupValues[1]
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "NewPasswords123!@",
            token = token
        )

        // act
        val updatedUser = userAccountService.updatePasswordWithToken(dto)

        // assert
        updatedUser.id shouldBe targetUser.id
        passwordSafetyProvider.checkPassword(dto.newPassword, updatedUser.encryptedPassword) shouldBe true
    }

    test("Test success") {
        // database context
        val targetUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(targetUser)

        // arrange
        val issuedToken = passwordResetTokenProvider.generate(
            targetUser.uuid.toString(), Instant.now().plus(15, ChronoUnit.MINUTES)
        )
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "NewPasswords123!@",
            token = issuedToken.token
        )

        // act
        val updatedUser = userAccountService.updatePasswordWithToken(dto)

        // assert
        updatedUser.id shouldBe targetUser.id
        passwordSafetyProvider.checkPassword(dto.newPassword, updatedUser.encryptedPassword) shouldBe true
    }

    test("Test if fails on DTO validation error") {
        // arrange
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "",
            token = ""
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePasswordWithToken(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("newPassword")
        details.shouldContainKey("token")
    }

    test("Test if fails on unsafe new password") {
        // database context
        val targetUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(targetUser)

        // arrange
        val issuedToken = passwordResetTokenProvider.generate(
            targetUser.uuid.toString(), Instant.now().plus(15, ChronoUnit.MINUTES)
        )
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "unsafe",
            token = issuedToken.token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePasswordWithToken(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("newPassword")
    }

    test("Test if fails when token is invalid") {
        // arrange
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "NewPasswords123!@",
            token = "INVALID TOKEN"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePasswordWithToken(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when user account identified by the token does not exist") {
        // arrange
        val issuedToken = passwordResetTokenProvider.generate(
            UUID.randomUUID().toString(), Instant.now().plus(15, ChronoUnit.MINUTES)
        )
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "NewPasswords123!@",
            token = issuedToken.token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePasswordWithToken(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the token userId claim is not a valid UUID") {
        // database context
        val targetUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(targetUser)

        // arrange
        val issuedToken = passwordResetTokenProvider.generate(
            targetUser.email, Instant.now().plus(15, ChronoUnit.MINUTES)
        )
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "NewPasswords123!@",
            token = issuedToken.token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePasswordWithToken(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when the token is not a password reset token") {
        // database context
        val targetUser = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(targetUser)

        // arrange
        val issuedAt = Instant.now()
        val otherToken = JWT.create()
            .withClaim(PasswordResetTokenProvider.CLAIM_USER_ID, targetUser.uuid.toString())
            .withIssuedAt(issuedAt)
            .withExpiresAt(issuedAt.plus(15, ChronoUnit.MINUTES))
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject("AuthenticationToken/1.0")
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))
        val dto = UpdatePasswordWithTokenDTO(
            newPassword = "NewPasswords123!@",
            token = otherToken
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePasswordWithToken(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }
})
