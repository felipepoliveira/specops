package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.auth.RefreshTokenDAO
import io.felipepoliveira.specops.features.auth.RefreshTokenModel
import io.felipepoliveira.specops.features.auth.UserAgentType
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.tests.ext.toPaginationResult
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Repository
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Repository
class MockedRefreshTokenDAO @Autowired constructor(
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val passwordSafetyProvider: PasswordSafetyProvider,
) : RefreshTokenDAO, BaseMockedDAO<Long, RefreshTokenModel>() {

    /**
     * The plain authentication code used as the current authentication code of all mocked refresh tokens
     */
    fun defaultMockedAuthenticationCode() = "MockedAuthenticationCode0123456789abcdefghijklmnopqrstuvwxyzABCD"

    /**
     * The plain authentication code used as the previous authentication code of all mocked refresh tokens
     */
    fun defaultMockedPreviousAuthenticationCode() = "MockedPreviousAuthenticationCode0123456789abcdefghijklmnopqrstuv"

    private fun mockRefreshToken(
        id: Long,
        sessionId: UUID,
        user: UserAccountModel,
        issuedAt: Instant = Instant.now(),
        expiresAt: Instant = issuedAt.plus(Duration.ofDays(7)),
    ) = RefreshTokenModel(
        currentEncryptedAuthenticationCode = passwordSafetyProvider.encryptPasswordToString(
            defaultMockedAuthenticationCode()
        ),
        expiresAt = expiresAt,
        id = id,
        issuedAt = issuedAt,
        previousEncryptedAuthenticationCode = passwordSafetyProvider.encryptPasswordToString(
            defaultMockedPreviousAuthenticationCode()
        ),
        sessionId = sessionId,
        user = user,
        originalClientIpAddress = "127.0.0.1",
        userAgentType = UserAgentType.WEB_BROWSER,
        userAgentName = "Firefox, Windows",
    )

    /**
     * Valid refresh token owned by `MockedUserAccountDAO.mockUserAccount1()`
     */
    fun mockRefreshToken1() = mockRefreshToken(
        id = 1,
        sessionId = UUID.fromString("0d1c6a4e-9f3b-4a8e-b2c7-5e6f7a8b9c01"),
        user = mockedUserAccountDAO.mockUserAccount1(),
    )

    /**
     * Second valid refresh token owned by `MockedUserAccountDAO.mockUserAccount1()`
     */
    fun mockRefreshToken2() = mockRefreshToken(
        id = 2,
        sessionId = UUID.fromString("1e2d7b5f-a04c-4b9f-83d8-6f7a8b9c0d12"),
        user = mockedUserAccountDAO.mockUserAccount1(),
    )

    /**
     * Valid refresh token owned by `MockedUserAccountDAO.mockUserAccount2()`
     */
    fun mockRefreshToken3() = mockRefreshToken(
        id = 3,
        sessionId = UUID.fromString("2f3e8c60-b15d-4ca0-94e9-7a8b9c0d1e23"),
        user = mockedUserAccountDAO.mockUserAccount2(),
    )

    /**
     * Expired refresh token owned by `MockedUserAccountDAO.mockUserAccount1()`
     */
    fun mockExpiredRefreshToken4() = mockRefreshToken(
        id = 4,
        sessionId = UUID.fromString("3a4f9d71-c26e-4db1-a5fa-8b9c0d1e2f34"),
        user = mockedUserAccountDAO.mockUserAccount1(),
        issuedAt = Instant.now().minus(Duration.ofDays(8)),
        expiresAt = Instant.now().minus(Duration.ofDays(1)),
    )

    /**
     * Return all refresh tokens in the mocked database context
     */
    fun all(): List<RefreshTokenModel> = database.toList()

    override fun deleteAllExpired() {
        val now = Instant.now()
        database.removeIf { d -> d.expiresAt.isBefore(now) }
    }

    override fun deleteAllFromSessionId(sessionId: UUID) {
        database.filter { d -> d.sessionId == sessionId }.forEach { d -> delete(d) }
    }

    override fun findBySessionId(sessionId: UUID): RefreshTokenModel? {
        return database.find { d -> d.sessionId == sessionId }
    }

    override fun findByUser(
        user: UserAccountModel,
        paginationParams: PaginationSearchParams
    ): PaginationResult<RefreshTokenModel> {
        return database
            .filter { d -> d.user.id == user.id }
            .toPaginationResult(paginationParams)
    }

    override fun removeFromContext(o: RefreshTokenModel) {
        database.removeIf { d -> d.id == o.id }
    }
}
