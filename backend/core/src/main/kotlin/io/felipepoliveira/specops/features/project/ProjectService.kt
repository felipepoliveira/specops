package io.felipepoliveira.specops.features.project

import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberDAO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.project.dto.UpsertProjectDTO
import io.felipepoliveira.specops.features.projectmember.ProjectMemberService
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.validation.SmartValidator
import java.time.Instant
import java.util.UUID

@Service
class ProjectService @Autowired constructor(
    private val projectDAO: ProjectDAO,
    private val organizationMemberDAO: OrganizationMemberDAO,
    private val projectMemberService: ProjectMemberService,
    private val organizationService: OrganizationService,
    private val userAccountService: UserAccountService,
    smartValidator: SmartValidator
): BaseService(smartValidator) {

    @Transactional
    fun create(
        requesterUuid: UUID,
        targetOrganizationUuid: UUID,
        dto: UpsertProjectDTO
    ): ProjectModel {
        // check for validation result
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch resources from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val organization = organizationService.assertFindByUuid(targetOrganizationUuid)

        // assert ownership and required role
        organizationService.assertIsOwnerOrMemberWithRole(
            requester, organization, OrganizationMemberRole.PROJECTS_WRITE
        )

        // check for duplicated name
        if (projectDAO.findByOrganizationAndName(organization, dto.name) != null) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "Project ${dto.name} already exists",
            )
        }

        val project = ProjectModel(
            id = null,
            createdAt = Instant.now(),
            name = dto.name,
            organization = organization,
            uuid = UUID.randomUUID(),
            members = mutableListOf()
        )
        projectDAO.persist(project)

        return project
    }

    internal fun findByUuid(uuid: UUID): ProjectModel {
        return projectDAO.findByUuid(uuid) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Project $uuid not found"
        )
    }

    fun findByUuid(requesterUuid: UUID, targetProjectUUID: UUID): ProjectModel {
        // fetch resources from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val project = findByUuid(targetProjectUUID)

        // check for authorization
        projectMemberService.assertIsOrganizationOwnerOrProjectWriterOrIsAProjectMember(requester, project)

        return project
    }

    fun searchProjects(
        requesterUuid: UUID,
        targetOrganizationUuid: UUID,
        searchCriteria: SearchCriteria,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<ProjectModel> {
        // fetch resources from DB
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val organization = organizationService.assertFindByUuid(targetOrganizationUuid)
        val orgMembership = organizationMemberDAO.findByOrganizationAndUser(organization, requester)

        // if the requester is the owner or an organization member with PROJECT_WRITE role it can list all projects from
        // the organization
        if (organization.owner.id == requester.id ||
            (orgMembership != null && orgMembership.roles.contains(OrganizationMemberRole.PROJECTS_WRITE))) {
            return projectDAO.searchByOrganization(
                organization,
                searchCriteria,
                paginationSearchParams
            )
        }

        // if the requester is not a member of the organization: forbid
        if (orgMembership == null) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "You are not a member of the organization",
            )
        }

        // only search for projects where the requester is a member
        return projectDAO.searchByMembership(orgMembership, searchCriteria, paginationSearchParams)
    }

}