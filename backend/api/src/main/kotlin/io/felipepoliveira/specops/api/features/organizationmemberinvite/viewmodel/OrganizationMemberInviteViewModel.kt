package io.felipepoliveira.specops.api.features.organizationmemberinvite.viewmodel

import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteModel
import java.time.Instant
import java.util.UUID

data class OrganizationMemberInviteViewModel(
    val createdAt: Instant,
    val email: String,
    val expiresAt: Instant,
    val roles: Set<OrganizationMemberRole>,
    val uuid: UUID,
) {

    companion object {
        fun from(source: Collection<OrganizationMemberInviteModel>) = source.map {
            OrganizationMemberInviteViewModel(it)
        }
    }

    constructor(source: OrganizationMemberInviteModel) : this(
        createdAt = source.createdAt,
        email = source.email,
        expiresAt = source.expiresAt,
        roles = source.roles,
        uuid = source.uuid
    )
}