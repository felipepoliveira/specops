package io.felipepoliveira.specops.features.organizationmemberinvite

import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberDAO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.organizationmemberinvite.dto.CreateOrganizationMemberInviteDTO
import io.felipepoliveira.specops.features.organizationmemberinvite.security.OrganizationMemberInviteTokenProvider
import io.felipepoliveira.specops.features.useraccount.UserAccountDAO
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.SmartValidator
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Service
class OrganizationMemberInviteService @Autowired constructor(
    private val organizationMemberDAO: OrganizationMemberDAO,
    private val organizationMemberInviteDAO: OrganizationMemberInviteDAO,
    private val organizationMemberInviteMail: OrganizationMemberInviteMail,
    private val organizationMemberInviteTokenProvider: OrganizationMemberInviteTokenProvider,
    private val organizationService: OrganizationService,
    private val userAccountDAO: UserAccountDAO,
    private val userAccountService: UserAccountService,
    validator: SmartValidator,
) : BaseService(validator) {

    companion object {
        /**
         * How long an invite is valid after its creation (#C1AD27E6 RN01)
         */
        val INVITE_EXPIRATION: Duration = Duration.ofDays(7)

        val MAX_ITEMS_PER_PAGE = 30
    }

    /**
     * Service for specification #C1AD27E6
     *
     *  Permite que o ator envie um convite
     *
     *  @throws BusinessRuleException for:
     *  - **CONFLICT**: If there is already an invite for the given e-mail in the organization
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto (e.g. empty or invalid e-mail)
     *  - **FORBIDDEN**: If the requester does not have the GERENTE_DE_MEMBROS permission in the organization
     *  - **NOT_FOUND**: If the requester user account or the organization was not found
     */
    @Transactional
    fun createOrganizationMemberInvite(
        requesterUuid: UUID,
        organizationUuid: UUID,
        dto: CreateOrganizationMemberInviteDTO
    ): OrganizationMemberInviteModel {
        // check for DTO validation errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch the requester and the organization from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val organization = organizationService.assertFindByUuid(organizationUuid)

        // the organization owner always has the ORGANIZATION_MEMBERS_WRITE permission
        organizationService.assertIsOwnerOrMemberWithRole(requester, organization, OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE)

        // check for duplicated invite in the organization
        if (organizationMemberInviteDAO.findByOrganizationAndEmail(organization, dto.email) != null) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "There is already an invite for the given e-mail in the organization",
            )
        }

        // if there is a user with the given email that is a member or owner of the organization
        // throw an error
        val targetUser = userAccountDAO.findByEmail(dto.email)
        if (targetUser != null && organizationService.isOwnerOrMemberWithRole(targetUser, organization)) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "The target user is already a organization member",
            )
        }

        // persist the new invite on the database
        val createdAt = Instant.now()
        val invite = OrganizationMemberInviteModel(
            createdAt = createdAt,
            email = dto.email,
            expiresAt = createdAt.plus(INVITE_EXPIRATION),
            id = null,
            organization = organization,
            sentBy = requester,
            roles = dto.roles,
            uuid = UUID.randomUUID(),
        )

        // the unique index on (organization, email) still guards against concurrent requests that passed the check above
        organizationMemberInviteDAO.persist(invite)

        // send the invite mail to the given e-mail
        organizationMemberInviteMail.sendInviteMail(
            invite = invite,
            organizationName = organization.name,
            lang = requester.preferredLanguage,
        )

        return invite
    }

    /**
     * Service for specification #C1195FB5
     *
     *  Permite que ator visualize convites cadastrados em uma organização
     *
     *  @throws BusinessRuleException for:
     *  - **FORBIDDEN**: If the requester is not the owner nor a member with the ORGANIZATION_MEMBERS_WRITE permission
     *  in the organization of the invite
     *  - **NOT_FOUND**: If the requester user account or the invite was not found
     */
    fun findByUuid(requesterUuid: UUID, targetInvitationUuid: UUID): OrganizationMemberInviteModel {
        val targetInvitation = findByUuid(targetInvitationUuid)
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        organizationService.assertIsOwnerOrMemberWithRole(
            requester,
            targetInvitation.organization,
            OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE
        )

        return targetInvitation
    }

    internal fun findByUuid(uuid: UUID): OrganizationMemberInviteModel {
        return organizationMemberInviteDAO.findByUuid(uuid) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Member invitation not found",
        )
    }

    /**
     * Service for specification #8290984E
     *
     *  Permite que o ator exclua um convite
     *
     *  @throws BusinessRuleException for:
     *  - **FORBIDDEN**: If the requester is not the owner nor a member with the ORGANIZATION_MEMBERS_WRITE permission
     *  in the organization of the invite
     *  - **NOT_FOUND**: If the requester user account or the invite was not found
     */
    @Transactional
    fun delete(requesterUuid: UUID, targetInvitation: UUID): OrganizationMemberInviteModel {
        // fetch data from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val invitation = findByUuid(targetInvitation)

        // assert that requester has the required role
        organizationService.assertIsOwnerOrMemberWithRole(requester, invitation.organization, OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE)

        // delete the invitation from database
        organizationMemberInviteDAO.delete(invitation)

        return invitation
    }

    fun findBySignedToken(token: String): OrganizationMemberInviteModel {
        // fetch the decoded token
        val decodedToken = organizationMemberInviteTokenProvider.validate(token)

        return organizationMemberInviteDAO.findByUuid(decodedToken.payload.invitationId) ?:
            throw BusinessRuleException(
                error = BusinessRuleError.INVALID_CREDENTIALS,
                message = "Invitation with ID ${decodedToken.payload.invitationId} was not found",
            )
    }

    /**
     * Service for specification #C1195FB5
     *
     *  Permite que ator visualize convites cadastrados em uma organização
     *
     *  @throws BusinessRuleException for:
     *  - **FORBIDDEN**: If the requester is not the owner nor a member with the ORGANIZATION_MEMBERS_WRITE permission
     *  in the organization
     *  - **NOT_FOUND**: If the requester user account or the organization was not found
     */
    fun search(
        requesterUuid: UUID,
        targetOrganizationUuid: UUID,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<OrganizationMemberInviteModel> {
        // fetch data from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val organization = organizationService.assertFindByUuid(targetOrganizationUuid)

        // assert membership role
        organizationService.assertIsOwnerOrMemberWithRole(requester, organization, OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE)

        // return data from database
        return organizationMemberInviteDAO.search(organization, searchCriteria, paginationSearchParams)
    }

}
