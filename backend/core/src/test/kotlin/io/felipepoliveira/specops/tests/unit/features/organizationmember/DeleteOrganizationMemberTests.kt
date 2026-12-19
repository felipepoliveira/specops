package io.felipepoliveira.specops.tests.unit.features.organizationmember

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberService
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class DeleteOrganizationMemberTests @Autowired constructor(
    private val mockedOrganizationDAO: MockedOrganizationDAO,
    private val mockedOrganizationMemberDAO: MockedOrganizationMemberDAO,
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val organizationMemberService: OrganizationMemberService,
) : FunSpec({

    beforeEach {
        mockedOrganizationDAO.clearContext()
        mockedOrganizationMemberDAO.clearContext()
        mockedUserAccountDAO.clearContext()
    }

    test("Test success") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember2()
        mockedOrganizationMemberDAO.addToContext(target)

        // act
        val removed = organizationMemberService.delete(requester.uuid, target.uuid)

        // assert
        removed.uuid shouldBe target.uuid
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldBeNull()
    }

    test("Test if a member with the ORGANIZATION_MEMBERS_WRITE role can remove another member") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember2()
        mockedOrganizationMemberDAO.addToContext(target)

        // act
        organizationMemberService.delete(requester.uuid, target.uuid)

        // assert
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldBeNull()
        mockedOrganizationMemberDAO.all() shouldHaveSize 1
    }

    test("Test if fails when the requester is a member without the ORGANIZATION_MEMBERS_WRITE role") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember1()
        mockedOrganizationMemberDAO.addToContext(target)
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember2())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.delete(requester.uuid, target.uuid)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldNotBeNull()
    }

    test("Test if fails when the requester is not the owner nor a member of the organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember1()
        mockedOrganizationMemberDAO.addToContext(target)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.delete(requester.uuid, target.uuid)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldNotBeNull()
    }

    test("Test if fails when the requester tries to remove itself") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember1()
        mockedOrganizationMemberDAO.addToContext(target)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.delete(requester.uuid, target.uuid)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldNotBeNull()
    }

    test("Test if fails when the target member does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.delete(requester.uuid, UUID.randomUUID())
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the requester does not exist") {
        // database context
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember2()
        mockedOrganizationMemberDAO.addToContext(target)

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.delete(UUID.randomUUID(), target.uuid)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
