package io.felipepoliveira.specops.tests.unit.features.auth

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.auth.RefreshTokenService
import io.felipepoliveira.specops.features.auth.dto.RotateRefreshTokenDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedRefreshTokenDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldMatch
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.time.Duration
import java.time.Instant
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class AuthenticateAndRotateTests @Autowired constructor(
    private val mockedRefreshTokenDAO: MockedRefreshTokenDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val passwordSafetyProvider: PasswordSafetyProvider,
    private val refreshTokenService: RefreshTokenService,
) : FunSpec({

    val sessionDuration = Duration.ofDays(7)

    beforeEach {
        mockedRefreshTokenDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val refreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(refreshToken)
        val currentEncryptedAuthCodeBeforeRotation = refreshToken.currentEncryptedAuthenticationCode

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = mockedRefreshTokenDAO.defaultMockedAuthenticationCode(),
            sessionDuration = sessionDuration,
            sessionId = refreshToken.sessionId,
        )
        val beforeRotation = Instant.now()

        // act
        val rotated = refreshTokenService.authenticateAndRotate(dto)

        // assert
        rotated.refreshToken.sessionId shouldBe refreshToken.sessionId
        rotated.refreshToken.user.id shouldBe refreshToken.user.id
        rotated.authenticationCode shouldNotBe dto.authenticationCode
        rotated.authenticationCode shouldMatch Regex("^[A-Za-z0-9]{64}$")
        passwordSafetyProvider.checkPassword(
            rotated.authenticationCode,
            rotated.refreshToken.currentEncryptedAuthenticationCode
        ) shouldBe true
        rotated.refreshToken.previousEncryptedAuthenticationCode shouldBe currentEncryptedAuthCodeBeforeRotation
        (rotated.refreshToken.issuedAt >= beforeRotation) shouldBe true
        rotated.refreshToken.expiresAt shouldBe rotated.refreshToken.issuedAt.plus(sessionDuration)
    }

    test("Test if the rotated authentication code can be used in a subsequent rotation") {
        // database context
        val refreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(refreshToken)
        val firstRotation = refreshTokenService.authenticateAndRotate(
            RotateRefreshTokenDTO(
                authenticationCode = mockedRefreshTokenDAO.defaultMockedAuthenticationCode(),
                sessionDuration = sessionDuration,
                sessionId = refreshToken.sessionId,
            )
        )

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = firstRotation.authenticationCode,
            sessionDuration = sessionDuration,
            sessionId = refreshToken.sessionId,
        )

        // act
        val secondRotation = refreshTokenService.authenticateAndRotate(dto)

        // assert
        secondRotation.authenticationCode shouldNotBe firstRotation.authenticationCode
        passwordSafetyProvider.checkPassword(
            secondRotation.authenticationCode,
            secondRotation.refreshToken.currentEncryptedAuthenticationCode
        ) shouldBe true
    }

    test("Test if removes expired refresh tokens from the database") {
        // database context
        val refreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(refreshToken)
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockExpiredRefreshToken4())

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = mockedRefreshTokenDAO.defaultMockedAuthenticationCode(),
            sessionDuration = sessionDuration,
            sessionId = refreshToken.sessionId,
        )

        // act
        refreshTokenService.authenticateAndRotate(dto)

        // assert
        mockedRefreshTokenDAO.all().map { it.id }.shouldContainExactly(refreshToken.id)
    }

    test("Test if fails when the session does not exist") {
        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = mockedRefreshTokenDAO.defaultMockedAuthenticationCode(),
            sessionDuration = sessionDuration,
            sessionId = UUID.randomUUID(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.authenticateAndRotate(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
    }

    test("Test if fails when given a wrong authentication code") {
        // database context
        val refreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(refreshToken)

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = "WRONG",
            sessionDuration = sessionDuration,
            sessionId = refreshToken.sessionId,
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.authenticateAndRotate(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
    }

    test("Test if fails when given the previous authentication code of the session") {
        // database context
        val refreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(refreshToken)

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = mockedRefreshTokenDAO.defaultMockedPreviousAuthenticationCode(),
            sessionDuration = sessionDuration,
            sessionId = refreshToken.sessionId,
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.authenticateAndRotate(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
    }

    test("Test if fails and revokes the session when reusing an authentication code that was already rotated") {
        // database context
        val refreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(refreshToken)

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = mockedRefreshTokenDAO.defaultMockedAuthenticationCode(),
            sessionDuration = sessionDuration,
            sessionId = refreshToken.sessionId,
        )
        refreshTokenService.authenticateAndRotate(dto)

        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.authenticateAndRotate(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
        mockedRefreshTokenDAO.findBySessionId(refreshToken.sessionId).shouldBeNull()
    }

    test("Test if fails when the session is expired") {
        // database context
        val expiredRefreshToken = mockedRefreshTokenDAO.mockExpiredRefreshToken4()
        mockedRefreshTokenDAO.addToContext(expiredRefreshToken)
        val expiresAtBeforeRotation = expiredRefreshToken.expiresAt

        // arrange
        val dto = RotateRefreshTokenDTO(
            authenticationCode = mockedRefreshTokenDAO.defaultMockedAuthenticationCode(),
            sessionDuration = sessionDuration,
            sessionId = expiredRefreshToken.sessionId,
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.authenticateAndRotate(dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
        expiredRefreshToken.expiresAt shouldBe expiresAtBeforeRotation
    }
})
