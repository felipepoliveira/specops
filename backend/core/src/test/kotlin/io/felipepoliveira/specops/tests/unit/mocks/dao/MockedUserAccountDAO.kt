package io.felipepoliveira.specops.tests.unit.mocks.dao

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.features.useraccount.UserAccountDAO
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
class MockedUserAccountDAO @Autowired constructor(
    private val passwordEncryptor: PasswordSafetyProvider,
) : UserAccountDAO, BaseMockedDAO<Long, UserAccountModel>() {

    fun defaultMockedUsersPassword() = "Senha123!#"

    /**
     * Create a mocked user account for tests purpose
     */
    fun mockUserAccount1() = UserAccountModel(
        createdAt = Instant.now(),
        email = "useraccount1@email.com",
        encryptedPassword = passwordEncryptor.encryptPasswordToString(defaultMockedUsersPassword()),
        id = 1,
        name = "User Account1",
        preferredLanguage = SupportedLanguage.PT_BR,
        uuid = UUID.fromString("5f9b4077-d345-4217-9104-e0c90c7414bc")
    )

    /**
     * Create a second mocked user account for tests purpose
     */
    fun mockUserAccount2() = UserAccountModel(
        createdAt = Instant.now(),
        email = "useraccount2@email.com",
        encryptedPassword = passwordEncryptor.encryptPasswordToString(defaultMockedUsersPassword()),
        id = 2,
        name = "User Account2",
        preferredLanguage = SupportedLanguage.PT_BR,
        uuid = UUID.fromString("a3e1c5d2-7b4f-4e6a-9c8d-1f2e3d4c5b6a")
    )

    /**
     * Create a third mocked user account for tests purpose
     */
    fun mockUserAccount3() = UserAccountModel(
        createdAt = Instant.now(),
        email = "useraccount3@email.com",
        encryptedPassword = passwordEncryptor.encryptPasswordToString(defaultMockedUsersPassword()),
        id = 3,
        name = "User Account3",
        preferredLanguage = SupportedLanguage.PT_BR,
        uuid = UUID.fromString("d4f2a6b8-3c5e-4f7a-8b9c-2e3f4a5b6c7d")
    )

    override fun findByEmail(email: String): UserAccountModel? {
        return database.find { d -> d.email == email }
    }

    override fun findByUuid(uuid: UUID): UserAccountModel? {
        return database.find { d -> d.uuid == uuid }
    }

    override fun removeFromContext(o: UserAccountModel) {
        database.removeIf { d -> d.id == o.id }
    }
}