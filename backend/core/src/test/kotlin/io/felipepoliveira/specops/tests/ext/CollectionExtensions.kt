package io.felipepoliveira.specops.tests.ext

import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationCount
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams

/**
 * Mocked specification to PaginationResult. Reproduces the same pagination behavior of the JPA implementation
 * where `page` starts at 1
 */
class MockedPaginationResult<T>(
    paginationSearchParams: PaginationSearchParams,
    private val callback: () -> Collection<T>
) : PaginationResult<T>(paginationSearchParams) {
    override fun count(): PaginationCount {
        val result = callback()
        return PaginationCount(
            itemsPerPage = paginationSearchParams.itemsPerPage.toLong(),
            totalItems = result.size.toLong()
        )
    }

    override fun data(): Collection<T> {
        val offset = (paginationSearchParams.page - 1) * paginationSearchParams.itemsPerPage
        return callback()
            .drop(offset)
            .take(paginationSearchParams.itemsPerPage)
    }

}

/**
 * Create a new reversed instance of this collection only if direction is `OrderDirection.DESC`
 */
fun <T> Collection<T>.andOrderDirection(dir: OrderDirection?): Collection<T> {
    if (dir == null || dir == OrderDirection.ASC) {
        return this
    }
    return this.reversed()
}

/**
 * Parse a collection into a thread-safe, memory-safe PaginationResult
 */
fun <T> Collection<T>.toPaginationResult(paginationSearchParams: PaginationSearchParams): PaginationResult<T> {
    return MockedPaginationResult(paginationSearchParams, callback = { this })
}
