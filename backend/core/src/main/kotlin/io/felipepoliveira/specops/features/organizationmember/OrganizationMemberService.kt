package io.felipepoliveira.specops.features.organizationmember

import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organizationmember.dto.CreateOrganizationMemberByInviteTokenDTO
import io.felipepoliveira.specops.features.organizationmember.dto.UpdateOrganizationMemberDTO
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteDAO
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteService
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import org.springframework.validation.SmartValidator
import java.time.Instant
import java.util.UUID

@Service
class OrganizationMemberService(
    private val organizationMemberDAO: OrganizationMemberDAO,
    private val organizationMemberInviteDAO: OrganizationMemberInviteDAO,
    private val organizationMemberInviteService: OrganizationMemberInviteService,
    private val organizationService: OrganizationService,
    private val userAccountService: UserAccountService,
    validator: SmartValidator
) : BaseService(validator) {

    /**
     * Service for specification #B8BA4312
     *
     *  Permite que o ator ingresse em uma Organização como Membro de Organização através de um Convite de Membro de
     *  Organização
     *
     *  @throws BusinessRuleException for:
     *  - **CONFLICT**: If the requester is already the owner or a member of the organization
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto
     *  - **FORBIDDEN**: If the requester e-mail does not match the e-mail associated with the invite
     *  - **INVALID_CREDENTIALS**: If the invite token is malformed / If the invite was not found (e.g. deleted)
     *  - **NOT_FOUND**: If the requester user account was not found
     */
    @Transactional
    fun createByOrganizationMemberInviteToken(
        requesterUuid: UUID,
        dto: CreateOrganizationMemberByInviteTokenDTO
    ): OrganizationMemberModel {
        // validate DTO
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch the target invite
        val invite = organizationMemberInviteService.findBySignedToken(dto.token)

        // fetch the requester
        val requester = userAccountService.assertFindByUuid(requesterUuid)

        // can not join if the requester have an different email with the one provided by the invitation
        if (!requester.email.equals(invite.email, ignoreCase = true)) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "The e-mail associated with your account '${requester.email}' doest not match with the email associated in the invitation",
            )
        }

        // if the requester user account is already a member FORBIDDEN
        if (organizationService.isOwnerOrMemberWithRole(requester, invite.organization)) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                "You are already a member of this organization"
            )
        }

        // create and persist the member in the database
        // delete the invite from database after finishing
        val member = OrganizationMemberModel(
            createdAt = Instant.now(),
            id = null,
            organization = invite.organization,
            roles = invite.roles,
            user = requester,
            uuid = UUID.randomUUID(),
        )
        organizationMemberDAO.persist(member)
        organizationMemberInviteDAO.delete(invite)

        return member
    }

    /**
     * Service for specification #F6AB3509
     *
     *  Permite que o ator remova um membro da organização
     *
     *  @throws BusinessRuleException for:
     *  - **FORBIDDEN**: If the requester is not the owner nor a member with the ORGANIZATION_MEMBERS_WRITE permission
     *  in the organization of the target member / If the requester is trying to remove itself
     *  - **NOT_FOUND**: If the requester user account or the target member was not found
     */
    @Transactional
    fun delete(
        requesterUuid: UUID,
        targetMemberUUID: UUID
    ): OrganizationMemberModel {
        // fetch data from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val member = findByUuid(targetMemberUUID)

        // assert that the requester has the required role and is from the same organization as the target member
        organizationService.assertIsOwnerOrMemberWithRole(
            requester,
            member.organization,
            OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE
        )

        // if the requester is trying to remove itself throw FORBIDDEN
        if (requester.id == member.user.id) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "You can not remove yourself from the organization"
            )
        }

        // delete from database
        organizationMemberDAO.delete(member)

        return member
    }

    internal fun findByUuid(targetMemberUUID: UUID): OrganizationMemberModel {
        return organizationMemberDAO.findByUuid(targetMemberUUID) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Member with UUID $targetMemberUUID not found",
        )
    }

    fun findByUuid(
        requesterUuid: UUID,
        targetMemberUUID: UUID
    ): OrganizationMemberModel {
        // fetch data from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val member = findByUuid(targetMemberUUID)

        // assert that requester is from the sabe organization
        organizationService.assertIsOwnerOrMember(requester, member.organization)

        return member
    }

    /**
     * Service for specification #27573B85
     *
     *  Permite que o ator edite um membro de organização
     *
     *  @throws BusinessRuleException for:
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto
     *  - **FORBIDDEN**: If the requester is not the owner nor a member with the ORGANIZATION_MEMBERS_WRITE permission
     *  in the organization of the target member
     *  - **NOT_FOUND**: If the requester user account or the target member was not found
     */
    @Transactional
    fun update(
        requesterUuid: UUID,
        targetMemberUUID: UUID,
        dto: UpdateOrganizationMemberDTO
    ): OrganizationMemberModel {
        // check for DTO data errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch data from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val member = findByUuid(targetMemberUUID)

        // assert that requester is from the sabe organization
        organizationService.assertIsOwnerOrMemberWithRole(requester, member.organization, OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE)

        // update the members in the database
        member.roles = dto.roles
        organizationMemberDAO.update(member)

        return member
    }

    /**
     * Service for specification #EAA7FDE0
     *
     *  Permite que o ator liste os membros de uma organização
     *
     *  @throws BusinessRuleException for:
     *  - **FORBIDDEN**: If the requester is not the owner nor a member with the ORGANIZATION_MEMBERS_WRITE permission
     *  in the organization
     *  - **NOT_FOUND**: If the requester user account or the organization was not found
     */
    fun searchOrganizationMembers(
        requesterUuid: UUID,
        targetOrganizationUuid: UUID,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<OrganizationMemberModel> {
        // fetch requesters and assert that the user is authorized
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val organization = organizationService.assertFindByUuid(targetOrganizationUuid)
        organizationService.assertIsOwnerOrMemberWithRole(requester, organization, OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE)

        // fetch the data from the database
        return organizationMemberDAO.search(organization, searchCriteria, paginationSearchParams)
    }

}