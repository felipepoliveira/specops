package io.felipepoliveira.specops.api.features.organizationmember.viewmodel

import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import java.time.Instant
import java.util.UUID

data class OrganizationMemberViewModel(
    val createdAt: Instant,
    val email: String,
    val name: String,
    val uuid: UUID
) {
    companion object {
        fun from(source: Collection<OrganizationMemberModel>) = source.map { OrganizationMemberViewModel(it) }
    }
    constructor(source: OrganizationMemberModel) : this(
        createdAt = source.createdAt,
        email = source.user.email,
        name = source.user.name,
        uuid = source.uuid
    )
}