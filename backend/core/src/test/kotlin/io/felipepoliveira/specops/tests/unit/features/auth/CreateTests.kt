package io.felipepoliveira.specops.tests.unit.features.auth

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.auth.RefreshTokenService
import io.felipepoliveira.specops.features.auth.UserAgentType
import io.felipepoliveira.specops.features.auth.dto.CreateRefreshTokenDTO
import io.felipepoliveira.specops.features.auth.dto.UserAgentDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedRefreshTokenDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldMatch
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.time.Duration
import java.time.Instant

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class CreateTests @Autowired constructor(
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
        val user = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(user)

        // arrange
        val dto = CreateRefreshTokenDTO(
            originalClientIpAddress = "127.0.0.1",
            sessionDuration = sessionDuration,
            userAgent = UserAgentDTO(type = UserAgentType.WEB_BROWSER, name = "Firefox, Windows"),
        )
        val beforeCreation = Instant.now()

        // act
        val created = refreshTokenService.create(user, dto)

        // assert
        val refreshToken = created.refreshToken
        created.authenticationCode shouldMatch Regex("^[A-Za-z0-9]{64}$")
        passwordSafetyProvider.checkPassword(
            created.authenticationCode,
            refreshToken.currentEncryptedAuthenticationCode
        ) shouldBe true
        refreshToken.previousEncryptedAuthenticationCode.shouldBeNull()
        (refreshToken.issuedAt >= beforeCreation) shouldBe true
        refreshToken.expiresAt shouldBe refreshToken.issuedAt.plus(sessionDuration)
        refreshToken.user.id shouldBe user.id
        refreshToken.originalClientIpAddress shouldBe "127.0.0.1"
        refreshToken.userAgentType shouldBe UserAgentType.WEB_BROWSER
        refreshToken.userAgentName shouldBe "Firefox, Windows"
        mockedRefreshTokenDAO.findBySessionId(refreshToken.sessionId).shouldNotBeNull()
    }

    test("Test if defines user agent type as UNKNOWN when user agent is not provided") {
        // database context
        val user = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(user)

        // arrange
        val dto = CreateRefreshTokenDTO(
            originalClientIpAddress = "127.0.0.1",
            sessionDuration = sessionDuration,
            userAgent = null,
        )

        // act
        val created = refreshTokenService.create(user, dto)

        // assert
        created.refreshToken.userAgentType shouldBe UserAgentType.UNKNOWN
        created.refreshToken.userAgentName.shouldBeNull()
    }

    test("Test if generates a distinct session and authentication code on each creation") {
        // database context
        val user = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(user)

        // arrange
        val dto = CreateRefreshTokenDTO(
            originalClientIpAddress = "127.0.0.1",
            sessionDuration = sessionDuration,
            userAgent = null,
        )

        // act
        val first = refreshTokenService.create(user, dto)
        val second = refreshTokenService.create(user, dto)

        // assert
        second.refreshToken.sessionId shouldNotBe first.refreshToken.sessionId
        second.authenticationCode shouldNotBe first.authenticationCode
    }

    test("Test if removes expired refresh tokens from the database") {
        // database context
        val user = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(user)
        val validRefreshToken = mockedRefreshTokenDAO.mockRefreshToken1()
        mockedRefreshTokenDAO.addToContext(validRefreshToken)
        mockedRefreshTokenDAO.addToContext(mockedRefreshTokenDAO.mockExpiredRefreshToken4())

        // arrange
        val dto = CreateRefreshTokenDTO(
            originalClientIpAddress = "127.0.0.1",
            sessionDuration = sessionDuration,
            userAgent = null,
        )

        // act
        val created = refreshTokenService.create(user, dto)

        // assert
        mockedRefreshTokenDAO.all().map { it.sessionId }
            .shouldContainExactlyInAnyOrder(validRefreshToken.sessionId, created.refreshToken.sessionId)
    }

    test("Test if fails on DTO validation error") {
        // database context
        val user = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(user)

        // arrange
        val dto = CreateRefreshTokenDTO(
            originalClientIpAddress = "1".repeat(256),
            sessionDuration = sessionDuration,
            userAgent = UserAgentDTO(type = UserAgentType.WEB_BROWSER, name = "a".repeat(256)),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            refreshTokenService.create(user, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("originalClientIpAddress")
        details.shouldContainKey("userAgent.name")
        mockedRefreshTokenDAO.all().shouldBeEmpty()
    }
})
