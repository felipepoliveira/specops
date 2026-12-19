package io.felipepoliveira.specops.api.components

import io.felipepoliveira.specops.dao.PaginationSearchParams
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.ResponseEntity
import kotlin.math.min

abstract class BaseRestController {

    fun <T> ok(bodyCallback: () -> T): ResponseEntity<T & Any> {
        return ResponseEntity.ok(bodyCallback())
    }

    /**
     * Extract from HttpServletRequest the default parameters to create a PaginationSearchParams from
     * HTTP query parameters:
     * `page`: Use to define the target page
     * `limit`: Use to define 'itemsPerPage' to limit pagination data
     */
    fun paginationSearchParamsFromRequest(req: HttpServletRequest, maxLimit: Int): PaginationSearchParams {
        val page = req.getParameter("page") ?: "1"
        val itemsPerPage = req.getParameter("limit") ?: "10"
        return PaginationSearchParams(
            page = page.toInt(),
            itemsPerPage = min(itemsPerPage.toInt(), maxLimit),
        )
    }
}