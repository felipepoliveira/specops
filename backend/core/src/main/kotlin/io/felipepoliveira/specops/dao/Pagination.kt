package io.felipepoliveira.specops.dao

import kotlin.math.ceil

/**
 * Represents the order direction
 */
enum class OrderDirection {
    ASC,
    DESC
}

data class PaginationCount(
    /**
     * The total amount of items delivered per page
     */
    val itemsPerPage: Long,
    /**
     * The total amount of items in the repository
     */
    val totalItems: Long,
) {
    val totalPages: Long
        get() = ceil(totalItems.toDouble() / itemsPerPage).toLong()
}

data class PaginationSearchParams(
    /**
     * The page used in pagination search
     */
    val page: Int,

    /**
     * The limit of items per page in each page in pagination
     */
    val itemsPerPage: Int,

)

abstract class PaginationResult<T>(
    val paginationSearchParams: PaginationSearchParams,
) {
    /**
     * Calculate the PaginationCount
     */
    abstract fun count(): PaginationCount

    /**
     * Return the data of pagination query
     */
    abstract fun data(): Collection<T>

}