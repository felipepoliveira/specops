package io.felipepoliveira.specops.tests.unit.features.organizationmemberinvite

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteService
import io.felipepoliveira.specops.features.organizationmemberinvite.dto.CreateOrganizationMemberInviteDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.components.MockedMailDelivery
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberInviteDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class CreateOrganizationMemberInviteTests @Autowired constructor(
    private val mockedMailDelivery: MockedMailDelivery,
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedOrganizationMemberInviteDAO: MockedOrganizationMemberInviteDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val organizationMemberInviteService: OrganizationMemberInviteService,
) : FunSpec({

    beforeEach {
        mockedMailDelivery.clearContext()
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberInviteDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "invited@email.com",
            roles = emptySet(),
        )

        // act
        val invite = organizationMemberInviteService.createOrganizationMemberInvite(
            requester.uuid, organization.uuid, dto
        )

        // assert
        invite.email shouldBe dto.email
        invite.organization.shouldNotBeNull().id shouldBe organization.id
        invite.sentBy.id shouldBe requester.id
        Duration.between(invite.createdAt, invite.expiresAt) shouldBe Duration.ofDays(7)
        val persistedInvite = mockedOrganizationMemberInviteDAO.findByUuid(invite.uuid).shouldNotBeNull()
        persistedInvite.email shouldBe dto.email
    }

    test("Test if invite mail is sent to the given e-mail with the link to join the organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "invited@email.com",
            roles = emptySet(),
        )

        // act
        val invite = organizationMemberInviteService.createOrganizationMemberInvite(
            requester.uuid, organization.uuid, dto
        )

        // assert
        mockedMailDelivery.sentMails shouldHaveSize 1
        val sentMail = mockedMailDelivery.sentMails.first()
        sentMail.to shouldBe dto.email
        val mailContent = sentMail.content.content.toString(StandardCharsets.UTF_8)
        mailContent shouldContain invite.uuid.toString()
        mailContent shouldContain organization.name
    }

    test("Test if user provided values are escaped in the invite mail") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        organization.name = "<b>Organization</b>"
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "invited@email.com",
            roles = emptySet(),
        )

        // act
        organizationMemberInviteService.createOrganizationMemberInvite(
            requester.uuid, organization.uuid, dto
        )

        // assert
        val mailContent = mockedMailDelivery.sentMails.first().content.content.toString(StandardCharsets.UTF_8)
        mailContent shouldNotContain "<b>Organization</b>"
        mailContent shouldContain "&lt;b&gt;Organization&lt;/b&gt;"
    }

    test("Test if invite is created when the e-mail was invited to another organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization2()
        mockedOrganizationDAO.addToContext(organization)
        val otherOrganizationInvite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(otherOrganizationInvite)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = otherOrganizationInvite.email,
            roles = emptySet(),
        )

        // act
        val invite = organizationMemberInviteService.createOrganizationMemberInvite(
            requester.uuid, organization.uuid, dto
        )

        // assert
        invite.organization.shouldNotBeNull().id shouldBe organization.id
        mockedOrganizationMemberInviteDAO.all() shouldHaveSize 2
    }

    test("Test if fails when there is already an invite for the e-mail in the organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        val existingInvite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(existingInvite)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = existingInvite.email,
            roles = emptySet(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.createOrganizationMemberInvite(
                requester.uuid, organization.uuid, dto
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.CONFLICT
        mockedOrganizationMemberInviteDAO.all() shouldHaveSize 1
        mockedMailDelivery.sentMails.shouldBeEmpty()
    }

    test("Test if fails when requester is not the organization owner") {
        // database context
        val owner = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(owner)
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "invited@email.com",
            roles = emptySet(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.createOrganizationMemberInvite(
                requester.uuid, organization.uuid, dto
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberInviteDAO.all().shouldBeEmpty()
        mockedMailDelivery.sentMails.shouldBeEmpty()
    }

    test("Test if fails when e-mail is invalid") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "not-an-email",
            roles = emptySet(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.createOrganizationMemberInvite(
                requester.uuid, organization.uuid, dto
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("email")
    }

    test("Test if fails when e-mail is empty") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "",
            roles = emptySet(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.createOrganizationMemberInvite(
                requester.uuid, organization.uuid, dto
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        val details = e.details.shouldNotBeNull()
        details.shouldContainKey("email")
    }

    test("Test if fails when organization does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "invited@email.com",
            roles = emptySet(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.createOrganizationMemberInvite(
                requester.uuid, UUID.randomUUID(), dto
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when requester does not exist") {
        // database context
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)

        // arrange
        val dto = CreateOrganizationMemberInviteDTO(
            email = "invited@email.com",
            roles = emptySet(),
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.createOrganizationMemberInvite(
                UUID.randomUUID(), organization.uuid, dto
            )
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
