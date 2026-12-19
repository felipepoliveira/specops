package io.felipepoliveira.specops.api.features.organization

/**
 * The relation between the requester and an organization, used to filter the requester organizations listing
 */
enum class UserOrganizationRole {
    /**
     * The requester is a member of the organization
     */
    MEMBER,
    /**
     * The requester is the owner of the organization
     */
    OWNER,

}
