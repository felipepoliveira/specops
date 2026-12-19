package io.felipepoliveira.specops.api.components

import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole

class Role {
    companion object {
        const val ORGANIZATIONS_READ = "ROLE_ORGANIZATION_MEMBERS_READ"
        /**
         * User can read OrganizationMemberModel.
         *
         * Related to routes in:
         * - `/organizations/:organizationId/members`
         * - `/organizations/organization-members`
         */
        const val ORGANIZATION_MEMBERS_READ = "ROLE_ORGANIZATION_MEMBERS_READ"

        /**
         * Related to routes in:
         * - `/organizations/:organizationId/members`
         * - `/organizations/organization-members`
         * @see OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE
         */
        const val ORGANIZATION_MEMBERS_WRITE = "ROLE_ORGANIZATION_MEMBERS_WRITE"

        fun a() {
            OrganizationMemberRole.ORGANIZATION_MEMBERS_WRITE
        }
    }
}