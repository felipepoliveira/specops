package io.felipepoliveira.specops.features.projectmember.dto

import io.felipepoliveira.specops.features.projectmember.ProjectMemberRole
import org.jetbrains.annotations.NotNull
import java.util.UUID

data class UpsertProjectMemberDTO(
    /**
     * The roles that will be associated to the organization member. If empty
     * it will automatically inherit READ-ONLY role
     */
    @field:NotNull
    val roles: Set<ProjectMemberRole>,
)