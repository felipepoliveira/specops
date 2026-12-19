package io.felipepoliveira.specops.tests.unit.features.organizationmemberinvite

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteService
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberInviteDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class DeleteOrganizationMemberInviteTests @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedOrganizationMemberDAO: MockedOrganizationMemberDAO,
    private val mockedOrganizationMemberInviteDAO: MockedOrganizationMemberInviteDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val organizationMemberInviteService: OrganizationMemberInviteService,
) : FunSpec({

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberDAO.clearContext()
        mockedOrganizationMemberInviteDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // act
        val deleted = organizationMemberInviteService.delete(requester.uuid, invite.uuid)

        // assert
        deleted.uuid shouldBe invite.uuid
        mockedOrganizationMemberInviteDAO.findByUuid(invite.uuid).shouldBeNull()
    }

    test("Test if a member with the ORGANIZATION_MEMBERS_WRITE role can delete the invite") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite2()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // act
        organizationMemberInviteService.delete(requester.uuid, invite.uuid)

        // assert
        mockedOrganizationMemberInviteDAO.findByUuid(invite.uuid).shouldBeNull()
    }

    test("Test if fails when the requester is a member without the ORGANIZATION_MEMBERS_WRITE role") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.delete(requester.uuid, invite.uuid)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberInviteDAO.findByUuid(invite.uuid).shouldNotBeNull()
    }

    test("Test if fails when the invite does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.delete(requester.uuid, UUID.randomUUID())
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the requester does not exist") {
        // database context
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val invite = mockedOrganizationMemberInviteDAO.mockOrganizationMemberInvite1()
        mockedOrganizationMemberInviteDAO.addToContext(invite)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberInviteService.delete(UUID.randomUUID(), invite.uuid)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
        mockedOrganizationMemberInviteDAO.findByUuid(invite.uuid).shouldNotBeNull()
    }
})
