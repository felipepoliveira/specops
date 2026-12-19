package io.felipepoliveira.specops.api.features.organization.viewmodel

import io.felipepoliveira.specops.api.features.useraccount.viewmodel.UserAccountViewModel
import io.felipepoliveira.specops.features.organization.OrganizationModel
import java.time.Instant
import java.util.UUID

/**
 * View model for OrganizationModel
 */
data class OrganizationViewModel(
    val createdAt: Instant,
    val name: String,
    val owner: UserAccountViewModel,
    val uuid: UUID,
) {
    constructor(source: OrganizationModel) : this(
        source.createdAt,
        source.name,
        UserAccountViewModel(source.owner),
        source.uuid,
    )
}