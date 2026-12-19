package io.felipepoliveira.specops.features.organization

import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.dto.CreateOrganizationDTO
import io.felipepoliveira.specops.features.organization.dto.UpdateOrganizationDTO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberDAO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.SmartValidator
import java.time.Instant
import java.util.UUID

@Service
class OrganizationService @Autowired constructor(
    private val organizationDAO: OrganizationDAO,
    private val organizationMemberDAO: OrganizationMemberDAO,
    validator: SmartValidator,
    private val userAccountService: UserAccountService
) : BaseService(validator) {

    companion object {
        /**
         * Maximum number of organizations a single user account can own (#95634EE1 RN02)
         */
        const val MAX_ORGANIZATIONS_PER_OWNER = 10

        /**
         * Maximum number of items per page in the organization listing (#6B76B398 RN02)
         */
        const val MAX_SEARCH_ITEMS_PER_PAGE = 30
    }

    /**
     *  Busca uma Organização pelo seu UUID
     *
     *  @throws BusinessRuleException for:
     *  - **NOT_FOUND**: If there is no organization identified by the given UUID
     */
    fun assertFindByUuid(uuid: UUID): OrganizationModel {
        return organizationDAO.findByUuid(uuid) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Could not find an organization identified by UUID: $uuid",
        )
    }

    fun assertIsOwnerOrMemberWithRole(
        user: UserAccountModel,
        organization: OrganizationModel,
        roles: OrganizationMemberRole) {

        if (!isOwnerOrMemberWithRole(user, organization, roles)) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "Your account is not authorize to access this service"
            )
        }
    }

    fun assertIsOwnerOrMember(user: UserAccountModel, organization: OrganizationModel) {
        if (!isOwnerOrMemberWithRole(user, organization)) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "Your account is not authorize to access this service"
            )
        }
    }

    /**
     * Service for specification #95634EE1
     *
     *  Permite que o ator crie uma organização em que ele seja dono
     *
     *  @throws BusinessRuleException for:
     *  - **CONFLICT**: If the requester already owns an organization with the given name
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto (e.g. name empty, shorter than 3 characters,
     *  with leading/trailing blank spaces or longer than 80 characters)
     *  - **FORBIDDEN**: If the requester already owns the maximum of 10 organizations
     *  - **NOT_FOUND**: If the requester user account was not found
     */
    @Transactional
    fun createOrganization(requesterUuid: UUID, dto: CreateOrganizationDTO): OrganizationModel {
        // check for DTO validation errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch the requester from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)

        // check if the requester has reached the limit of owned organizations
        if (organizationDAO.countByOwner(requester) >= MAX_ORGANIZATIONS_PER_OWNER) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "The requester already owns the maximum of $MAX_ORGANIZATIONS_PER_OWNER organizations",
            )
        }

        // check for duplicated name
        if (organizationDAO.findByOwnerAndName(requester, dto.name) != null) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "There is already an organization with the given name",
            )
        }

        // persist the new organization on the database and return it
        val organization = OrganizationModel(
            createdAt = Instant.now(),
            id = null,
            name = dto.name,
            owner = requester,
            uuid = UUID.randomUUID(),
        )

        return organizationDAO.persist(organization)
    }

    fun isOwnerOrMemberWithRole(
        user: UserAccountModel,
        organization: OrganizationModel,
        vararg requiredRoles: OrganizationMemberRole
    ): Boolean {

        // if the given user is the owner return true
        if (organization.owner.id == user.id) {
            return true
        }

        // if the user is not a member return false
        val membership = organizationMemberDAO.findByOrganizationAndUser(organization, user) ?: return false

        // if the required roles array is empty return it means that no specific role is required
        if (requiredRoles.isEmpty()) {
            return true
        }

        // return true if any
        return requiredRoles.any { role -> membership.roles.contains(role) }
    }

    /**
     * Service for specification #6B76B398
     *
     *  Permite que ator visualize dados de organizações em que ele é membro
     *
     *  @throws BusinessRuleException for:
     *  - **NOT_FOUND**: If the requester user account was not found
     */
    fun searchByMembership(
        requesterUuid: UUID,
        criteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel> {
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        return organizationDAO.searchByMember(requester, criteria, paginationSearchParams)
    }

    /**
     * Service for specification #6B76B398
     *
     *  Permite que ator visualize dados de organizações em que ele é membro. The number of items per page is limited
     *  to 30: greater values are reduced to this limit
     *
     *  @throws BusinessRuleException for:
     *  - **NOT_FOUND**: If the requester user account was not found
     */
    fun searchByOwner(
        requesterUuid: UUID,
        criteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel> {
        // assert that requester exists
        val requester = userAccountService.assertFindByUuid(requesterUuid)

        // apply the maximum number of items per page
        val paginationParams = paginationSearchParams.copy(
            itemsPerPage = paginationSearchParams.itemsPerPage.coerceAtMost(MAX_SEARCH_ITEMS_PER_PAGE)
        )

        return organizationDAO.searchByOwner(requester, criteria, paginationParams)
    }

    /**
     * Service for specification #913CC8B5
     *
     *  Permite que ator edite dados da organização
     *
     *  @throws BusinessRuleException for:
     *  - **CONFLICT**: If the owner already has another organization with the given name
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto (e.g. name empty, shorter than 3 characters,
     *  with leading/trailing blank spaces or longer than 80 characters)
     *  - **FORBIDDEN**: If the requester is not the owner of the organization (DONO_DE_ORGANIZAÇÃO permission)
     *  - **NOT_FOUND**: If the requester user account or the organization was not found
     */
    @Transactional
    fun updateOrganization(
        requesterUuid: String,
        organizationUuid: String,
        dto: UpdateOrganizationDTO
    ): OrganizationModel {
        // check for DTO validation errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch the requester and the organization from database
        val requester = userAccountService.assertFindByUuid(UUID.fromString(requesterUuid))
        val organization = organizationDAO.findByUuid(UUID.fromString(organizationUuid)) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Could not find an organization identified by UUID: $organizationUuid",
        )

        // only the organization owner has the DONO_DE_ORGANIZAÇÃO permission
        if (organization.owner.id != requester.id) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "Only the organization owner can edit the organization",
            )
        }

        // check for duplicated name in other organizations of the same owner
        val organizationWithSameName = organizationDAO.findByOwnerAndName(requester, dto.name)
        if (organizationWithSameName != null && organizationWithSameName.uuid != organization.uuid) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "There is already an organization with the given name",
            )
        }

        // update the organization on the database and return it
        organization.name = dto.name
        return organizationDAO.update(organization)
    }

}