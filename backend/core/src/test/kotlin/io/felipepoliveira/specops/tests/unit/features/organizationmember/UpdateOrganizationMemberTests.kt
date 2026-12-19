package io.felipepoliveira.specops.tests.unit.features.organizationmember

import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberService
import io.felipepoliveira.specops.features.organizationmember.dto.UpdateOrganizationMemberDTO
import io.felipepoliveira.specops.tests.UnitTestsConfiguration
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedOrganizationMemberDAO
import io.felipepoliveira.specops.tests.unit.mocks.dao.MockedUserAccountDAO
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ContextConfiguration
import java.util.UUID

@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class UpdateOrganizationMemberTests @Autowired constructor(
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

        // arrange
        val dto = UpdateOrganizationMemberDTO(
            roles = setOf(OrganizationMemberRole.PROJECTS_READ, OrganizationMemberRole.PROJECTS_WRITE)
        )

        // act
        val updated = organizationMemberService.update(requester.uuid, target.uuid, dto)

        // assert
        updated.roles.shouldContainExactly(OrganizationMemberRole.PROJECTS_READ, OrganizationMemberRole.PROJECTS_WRITE)
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldNotBeNull().roles shouldBe dto.roles
    }

    test("Test if a member with the ORGANIZATION_MEMBERS_WRITE role can edit another member") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount2()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember2()
        mockedOrganizationMemberDAO.addToContext(target)

        // arrange
        val dto = UpdateOrganizationMemberDTO(roles = setOf(OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE))

        // act
        val updated = organizationMemberService.update(requester.uuid, target.uuid, dto)

        // assert
        updated.roles.shouldContainExactly(OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE)
    }

    test("Test if fails when the requester is a member without the ORGANIZATION_MEMBERS_WRITE role") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        mockedOrganizationMemberDAO.addToContext(mockedOrganizationMemberDAO.mockOrganizationMember1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember2()
        mockedOrganizationMemberDAO.addToContext(target)

        // arrange
        val dto = UpdateOrganizationMemberDTO(roles = setOf(OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE))

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.update(requester.uuid, target.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
        mockedOrganizationMemberDAO.findByUuid(target.uuid).shouldNotBeNull().roles.shouldBeEmpty()
    }

    test("Test if fails when the requester is not the owner nor a member of the organization") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount3()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember1()
        mockedOrganizationMemberDAO.addToContext(target)

        // arrange
        val dto = UpdateOrganizationMemberDTO(roles = setOf())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.update(requester.uuid, target.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }

    test("Test if fails when the target member does not exist") {
        // database context
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())

        // arrange
        val dto = UpdateOrganizationMemberDTO(roles = setOf())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.update(requester.uuid, UUID.randomUUID(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }

    test("Test if fails when the requester does not exist") {
        // database context
        mockedOrganizationDAO.addToContext(mockedOrganizationDAO.mockOrganization1())
        val target = mockedOrganizationMemberDAO.mockOrganizationMember2()
        mockedOrganizationMemberDAO.addToContext(target)

        // arrange
        val dto = UpdateOrganizationMemberDTO(roles = setOf())

        // act
        val e = shouldThrow<BusinessRuleException> {
            organizationMemberService.update(UUID.randomUUID(), target.uuid, dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.NOT_FOUND
    }
})
