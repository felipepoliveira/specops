package io.felipepoliveira.specops.features.project.dto

import jakarta.validation.constraints.Size
import org.jetbrains.annotations.NotNull

data class UpsertProjectDTO(
    @field:NotNull
    @field:Size(min = 1, max = 120)
    val name: String,
)