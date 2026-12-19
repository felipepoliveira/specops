package io.felipepoliveira.specops.tests.unit.features.organization

import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organization.dto.CreateOrganizationDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.security.EmailConfirmationTokenProvider
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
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
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class CreateOrganizationTests @Autowired constructor(
    val emailConfirmationTokenProvider: EmailConfirmationTokenProvider,
    val mockedOrganizationDAO: MockedOrganizationDAO,
    val mockedUserAccountDAO: MockedUserAccountDAO,
    val organizationService: OrganizationService,
    val passwordSafetyProvider: PasswordSafetyProvider,
) : FunSpec({

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test if organization is created") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = "Organization 1"
        )

        // act
        val createdOrg = organizationService.createOrganization(
            requester.uuid, dto
        )

        // assert
        createdOrg.uuid.shouldNotBeNull()
        createdOrg.name shouldBe dto.name
        createdOrg.createdAt.shouldNotBeNull()
        createdOrg.owner.id shouldBe requester.id
        val persistedOrg = mockedOrganizationDAO.findByUuid(createdOrg.uuid).shouldNotBeNull()
        persistedOrg.name shouldBe dto.name
        persistedOrg.owner.id shouldBe requester.id
        mockedOrganizationDAO.countByOwner(requester) shouldBe 1
    }

    test("Test if organization is created when requester owns less than 10 organizations") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.mockOrganizationsOwnedBy(requester, 9).forEach { mockedOrganizationDAO.addToContext(it) }

        // arrange
        val dto = CreateOrganizationDTO(
            name = "Organization 10"
        )

        // act
        val createdOrg = organizationService.createOrganization(requester.uuid, dto)

        // assert
        createdOrg.name shouldBe dto.name
        mockedOrganizationDAO.countByOwner(requester) shouldBe 10
    }

    test("Test if fails when requester already owns 10 organizations") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.mockOrganizationsOwnedBy(requester, 10).forEach { mockedOrganizationDAO.addToContext(it) }

        // arrange
        val dto = CreateOrganizationDTO(
            name = "Organization 11"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationDAO.countByOwner(requester) shouldBe 10
    }

    test("Test if fails when requester already owns an organization with the given name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val existingOrganization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(existingOrganization)

        // arrange
        val dto = CreateOrganizationDTO(
            name = existingOrganization.name
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.CONFLICT
    }

    test("Test if organization is created when another owner has an organization with the same name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val otherOwnerOrganization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(otherOwnerOrganization)

        // arrange
        val dto = CreateOrganizationDTO(
            name = otherOwnerOrganization.name
        )

        // act
        val createdOrg = organizationService.createOrganization(requester.uuid, dto)

        // assert
        createdOrg.name shouldBe dto.name
        createdOrg.owner.id shouldBe requester.id
        createdOrg.owner.id shouldNotBe otherOwnerOrganization.owner.id
    }

    test("Test if fails when DTO data is incorrect") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = ""
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
    }

    test("Test if organization is created with a name of 3 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = "Org"
        )

        // act
        val createdOrg = organizationService.createOrganization(requester.uuid, dto)

        // assert
        createdOrg.name shouldBe dto.name
        mockedOrganizationDAO.findByUuid(createdOrg.uuid).shouldNotBeNull().name shouldBe dto.name
    }

    test("Test if fails when name is shorter than 3 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = "Or"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
        mockedOrganizationDAO.countByOwner(requester) shouldBe 0
    }

    test("Test if organization is created with a name of 80 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = "O".repeat(80)
        )

        // act
        val createdOrg = organizationService.createOrganization(requester.uuid, dto)

        // assert
        createdOrg.name shouldBe dto.name
    }

    test("Test if fails when name is longer than 80 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = "O".repeat(81)
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
    }

    test("Test if fails when name starts with blank spaces") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = " Organization 1"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
    }

    test("Test if fails when name ends with blank spaces") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationDTO(
            name = "Organization 1 "
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
    }

    test("Test if fails when requester does not exist") {
        // arrange
        val dto = CreateOrganizationDTO(
            name = "Organization 1"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.createOrganization(UUID.randomUUID(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
