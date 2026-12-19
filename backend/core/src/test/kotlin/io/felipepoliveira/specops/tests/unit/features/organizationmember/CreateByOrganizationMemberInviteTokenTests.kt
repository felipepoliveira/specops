package io.felipepoliveira.specops.tests.unit.features.organizationmember

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberService
import io.felipepoliveira.specops.features.organizationmember.dto.CreateOrganizationMemberByInviteTokenDTO
import io.felipepoliveira.specops.features.organizationmemberinvite.security.OrganizationMemberInviteTokenProvider
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberInviteDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class CreateByOrganizationMemberInviteTokenTests @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedOrganizationMemberDAO: MockedOrganizationMemberDAO,
    private val mockedOrganizationMemberInviteDAO: MockedOrganizationMemberInviteDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val organizationMemberInviteTokenProvider: OrganizationMemberInviteTokenProvider,
    private val organizationMemberService: OrganizationMemberService,
) : FunSpec({

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberDAO.clearContext()
        mockedOrganizationMemberInviteDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        mockedUserAccountDAO.addToContext(mockedUserAccountDAO.mockUserAccount1())
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        val organization = mockedOrganizationDAO.mockOrganization1()
        mockedOrganizationDAO.addToContext(organization)
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(
            token = organizationMemberInviteTokenProvider.generate(invite).token
        )

        // act
        val member = organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)

        // assert
        member.user.id shouldBe requester.id
        member.organization.id shouldBe organization.id
        mockedOrganizationMemberDAO.findByUuid(member.uuid).shouldNotBeNull()
    }

    test("Test if the invite is removed after the member is created") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(
            token = organizationMemberInviteTokenProvider.generate(invite).token
        )

        // act
        organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)

        // assert
        mockedOrganizationMemberInviteDAO.findByUuid(invite.uuid).shouldBeNull()
        mockedOrganizationMemberDAO.all() shouldHaveSize 1
    }

    test("Test if fails when the token is blank") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(token = "")

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.DATA_VALIDATION_RULES
        e.details.shouldNotBeNull().shouldContainKey("token")
    }

    test("Test if fails when the token is malformed") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(token = "not-a-jwt")

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
        mockedOrganizationMemberDAO.all().shouldBeEmpty()
    }

    test("Test if fails when the invite was deleted") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())

        // arrange
        val deletedInvite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        val dto = CreateOrganizationMemberByInviteTokenDTO(
            token = organizationMemberInviteTokenProvider.generate(deletedInvite).token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.INVALID_CREDENTIALS
        mockedOrganizationMemberDAO.all().shouldBeEmpty()
    }

    test("Test if fails when the requester e-mail does not match the invite e-mail") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(
            token = organizationMemberInviteTokenProvider.generate(invite).token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberDAO.all().shouldBeEmpty()
    }

    test("Test if fails when the requester is already a member of the organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(
            token = organizationMemberInviteTokenProvider.generate(invite).token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.createByOrganizationMemberInviteToken(requester.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.CONFLICT
        mockedOrganizationMemberDAO.all() shouldHaveSize 1
    }

    test("Test if fails when the requester does not exist") {
        // database context
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // arrange
        val dto = CreateOrganizationMemberByInviteTokenDTO(
            token = organizationMemberInviteTokenProvider.generate(invite).token
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.createByOrganizationMemberInviteToken(UUID.randomUUID(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
