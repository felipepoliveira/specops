package io.felipepoliveira.specops.features.organizationmember


/**
 * Granted roles for organization member
 */
enum class OrganizationMemberRole {

    /**
     * User can create new OrganizationMemberModel or its related entities or update its existing
     * ones:
     * - OrganizationMemberModel: Read, Write
     * - OrganizationMemberInviteModel: Read, Write
     * @see OrganizationMemberModel
     * @see io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteModel
     */
    ORGANIZATION_MEMBERS_WRITE,

    /**
     * User can read data related to ProjectModel or its related entites
     * - ProjectModel: Read
     * @see io.felipepoliveira.specops.features.project.ProjectModel
     */
    PROJECTS_READ,

    /**
     * User can create new ProjectModel or its related entities or update its existing ones:
     * - ProjectModel: Read, Write
     * @see io.felipepoliveira.specops.features.project.ProjectModel
     */
    PROJECTS_WRITE,

}