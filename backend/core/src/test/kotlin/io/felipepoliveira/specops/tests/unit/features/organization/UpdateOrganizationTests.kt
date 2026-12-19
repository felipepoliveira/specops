package io.felipepoliveira.specops.tests.unit.features.organization

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organization.dto.UpdateOrganizationDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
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
class UpdateOrganizationTests @Autowired constructor(
    val mockedOrganizationDAO: MockedOrganizationDAO,
    val mockedUserAccountDAO: MockedUserAccountDAO,
    val organizationService: OrganizationService,
) : FunSpec({

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Organization 1 Renamed"
        )

        // act
        val updatedOrg = organizationService.updateOrganization(
            requester.uuid.toString(), organization.uuid.toString(), dto
        )

        // assert
        updatedOrg.uuid shouldBe organization.uuid
        updatedOrg.name shouldBe dto.name
        updatedOrg.owner.id shouldBe requester.id
        val persistedOrg = mockedOrganizationDAO.findByUuid(organization.uuid).shouldNotBeNull()
        persistedOrg.name shouldBe dto.name
    }

    test("Test if organization is updated keeping its current name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = organization.name
        )

        // act
        val updatedOrg = organizationService.updateOrganization(
            requester.uuid.toString(), organization.uuid.toString(), dto
        )

        // assert
        updatedOrg.name shouldBe dto.name
    }

    test("Test if organization is updated with a name of 3 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Org"
        )

        // act
        val updatedOrg = organizationService.updateOrganization(
            requester.uuid.toString(), organization.uuid.toString(), dto
        )

        // assert
        updatedOrg.name shouldBe dto.name
        mockedOrganizationDAO.findByUuid(organization.uuid).shouldNotBeNull().name shouldBe dto.name
    }

    test("Test if fails when name is shorter than 3 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        val originalName = organization.name

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Or"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
        mockedOrganizationDAO.findByUuid(organization.uuid).shouldNotBeNull().name shouldBe originalName
    }

    test("Test if organization is updated with a name of 80 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "O".repeat(80)
        )

        // act
        val updatedOrg = organizationService.updateOrganization(
            requester.uuid.toString(), organization.uuid.toString(), dto
        )

        // assert
        updatedOrg.name shouldBe dto.name
    }

    test("Test if fails when name is empty") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = ""
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
    }

    test("Test if fails when name is longer than 80 characters") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "O".repeat(81)
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
        mockedOrganizationDAO.findByUuid(organization.uuid).shouldNotBeNull().name shouldBe organization.name
    }

    test("Test if fails when name starts with blank spaces") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = " Organization 1 Renamed"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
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
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Organization 1 Renamed "
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("name")
    }

    test("Test if fails when owner already has another organization with the given name") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        val otherOrganization = mockedOrganizationDAO.mockOrganization2()
        mockedOrganizationDAO.addToContext(otherOrganization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = otherOrganization.name
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.CONFLICT
    }

    test("Test if fails when requester is not the organization owner") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedUserAccountDAO.addToContext(mockedUserAccountDAO.mockUserAccount1())
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Organization 1 Renamed"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationDAO.findByUuid(organization.uuid).shouldNotBeNull().name shouldBe organization.name
    }

    test("Test if fails when organization does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Organization 1 Renamed"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(requester.uuid.toString(), UUID.randomUUID().toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when requester does not exist") {
        // database context
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = UpdateOrganizationDTO(
            name = "Organization 1 Renamed"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationService.updateOrganization(UUID.randomUUID().toString(), organization.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
