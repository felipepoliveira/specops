package io.felipepoliveira.specops.features.projectmember

import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberDAO
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.project.ProjectDAO
import io.felipepoliveira.specops.features.project.ProjectModel
import io.felipepoliveira.specops.features.projectmember.dto.UpsertProjectMemberDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.SmartValidator
import java.util.UUID

@Service
class ProjectMemberService(
    private val organizationMemberDAO: OrganizationMemberDAO,
    private val projectDAO: ProjectDAO,
    private val projectMemberDAO: ProjectMemberDAO,
    private val organizationService: OrganizationService,
    private val userAccountService: UserAccountService,
    smartValidator: SmartValidator
) : BaseService(smartValidator) {

    fun assertIsOrganizationOwnerOrProjectWriterOrIsAProjectMember(
        user: UserAccountModel,
        project: ProjectModel,
    ) {
        return assertIsOrganizationOwnerOrProjectWriterOrIsAProjectMemberWithRole(user, project, null)
    }

    fun assertIsOrganizationOwnerOrProjectWriterOrIsAProjectMemberWithRole(
        user: UserAccountModel,
        project: ProjectModel,
        requiredRole: ProjectMemberRole?
    ) {
        // if the user is the owner of the organization: Authorized
        if (project.organization.owner.id == user.id) {
            return
        }

        // check if the user is a member of the organization
        val organizationMembership = organizationMemberDAO.findByOrganizationAndUser(project.organization, user) ?:
        throw BusinessRuleException(
            error = BusinessRuleError.FORBIDDEN,
            message = "You are not a member of organization ${project.organization.name}"
        )

        // if the membership of the user is PROJECT_WRITER: Authorized
        if (organizationMembership.roles.contains(OrganizationMemberRole.PROJECTS_WRITE)) {
            return
        }

        // if the required role is given check if the user is a member of the project and have the required role

        // check for user membership
        val projectMembership = projectMemberDAO.findByOrganizationMemberAndProject(organizationMembership, project) ?:
        throw BusinessRuleException(
            error = BusinessRuleError.FORBIDDEN,
            message = "You are not a member of the project ${project.name}"
        )

        // if no role is required exit the verification method
        if (requiredRole == null) {
            return
        }

        // check for the required role
        if (!projectMembership.roles.contains(requiredRole)) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "You do not have the required role ${requiredRole.name}"
            )
        }
    }

    @Transactional
    fun create(
        requesterUuid: UUID,
        targetProjectUUID: UUID,
        targetOrganizationMemberUUID: UUID,
        dto: UpsertProjectMemberDTO
    ): ProjectMemberModel {
        // check for validation results
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch resources data
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val targetOrganizationMember = findOrganizationMemberByUuid(targetOrganizationMemberUUID)
        val targetProject = findProjectByUuid(targetProjectUUID)

        // assert that the requester has authorization over the organization owned by the target project
        organizationService.assertIsOwnerOrMemberWithRole(
            requester,
            targetProject.organization,
            OrganizationMemberRole.PROJECTS_WRITE
        )
        // assert that the requester has authorization over the organization owned by the target member
        organizationService.assertIsOwnerOrMemberWithRole(
            requester,
            targetOrganizationMember.organization,
            OrganizationMemberRole.PROJECTS_WRITE
        )

        val projectMember = ProjectMemberModel(
            id = null,
            member = targetOrganizationMember,
            project = targetProject,
            roles = dto.roles,
            uuid = UUID.randomUUID(),
        )
        projectMemberDAO.persist(projectMember)

        return projectMember
    }

    @Transactional
    fun delete(requesterUuid: UUID, targetProjectUUID: UUID): ProjectMemberModel {
        // fetch resources from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val targetProjectMember = findByUuid(targetProjectUUID)

        // check for authorization
        organizationService.assertIsOwnerOrMemberWithRole(
            requester,
            targetProjectMember.member.organization,
            OrganizationMemberRole.PROJECTS_WRITE
        )

        // delete from database
        projectMemberDAO.delete(targetProjectMember)

        return targetProjectMember
    }

    @Transactional
    fun update(requesterUuid: UUID, targetProjectMemberUUID: UUID, dto: UpsertProjectMemberDTO): ProjectMemberModel {
        // check for validation errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch resources from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val targetProjectMember = findByUuid(targetProjectMemberUUID)

        // assert authorization
        organizationService.assertIsOwnerOrMemberWithRole(
            requester,
            targetProjectMember.member.organization,
            OrganizationMemberRole.PROJECTS_WRITE
        )

        // update on database
        targetProjectMember.roles = dto.roles
        projectMemberDAO.update(targetProjectMember)

        return targetProjectMember
    }

    internal fun findByUuid(uuid: UUID): ProjectMemberModel {
        return projectMemberDAO.findByUuid(uuid) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Could not find project member identified by UUID: $uuid"
        )
    }

    fun findByUuid(requesterUuid: UUID, targetProjectMemberUUID: UUID): ProjectMemberModel {
        // fetch resources from database
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val targetProjectMember = findByUuid(targetProjectMemberUUID)

        // assert authorization over resource
        assertIsOrganizationOwnerOrProjectWriterOrIsAProjectMember(requester, targetProjectMember.project)

        return targetProjectMember
    }

    private fun findOrganizationMemberByUuid(uuid: UUID): OrganizationMemberModel {
        return organizationMemberDAO.findByUuid(uuid) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Organization member with UUID '$uuid' not found"
        )
    }

    private fun findProjectByUuid(projectUUID: UUID): ProjectModel {
        return projectDAO.findByUuid(projectUUID) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Project $projectUUID not found"
        )
    }

}