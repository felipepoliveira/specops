package io.felipepoliveira.specops.api.features.organization

import io.felipepoliveira.specops.api.components.BaseRestController
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.organization.viewmodel.OrganizationViewModel
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.features.organization.OrderField
import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organization.SearchCriteria
import io.felipepoliveira.specops.utils.tryParseEnum
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/my/organizations")
class MyOrganizationsController @Autowired constructor(
    private val organizationService: OrganizationService
) : BaseRestController() {

    /**
     * Extract from HttpServletRequest the search criteria from HTTP query parameters:
     * `query`, `orderDirection` and `orderField`
     */
    private fun fetchSearchParamsFromRequest(request: HttpServletRequest) = SearchCriteria(
        query = request.getParameter("query"),
        orderDirection = tryParseEnum<OrderDirection>(request.getParameter("orderDirection")),
        orderField = tryParseEnum<OrderField>(request.getParameter("orderField")),
    )

    /**
     * Prepare the pagination query of the requester organizations filtered by the given role
     */
    private fun searchMyOrganizations(
        client: RequestClient,
        role: UserOrganizationRole,
        request: HttpServletRequest,
    ): PaginationResult<OrganizationModel> = when (role) {
        UserOrganizationRole.MEMBER -> organizationService.searchByMembership(
            client.userId(),
            criteria = fetchSearchParamsFromRequest(request),
            paginationSearchParams = paginationSearchParamsFromRequest(request, OrganizationService.MAX_SEARCH_ITEMS_PER_PAGE)
        )
        UserOrganizationRole.OWNER -> organizationService.searchByOwner(
            client.userId(),
            criteria = fetchSearchParamsFromRequest(request),
            paginationSearchParams = paginationSearchParamsFromRequest(request, OrganizationService.MAX_SEARCH_ITEMS_PER_PAGE)
        )
    }

    /**
     * Endpoint for specification #6B76B398
     *
     * Return the data of the requester organizations filtered by the given role
     */
    @GetMapping
    fun search(
        @AuthenticationPrincipal client: RequestClient,
        @RequestParam role: UserOrganizationRole,
        request: HttpServletRequest,
    ) = ok {
        searchMyOrganizations(client, role, request).data().map { OrganizationViewModel(it) }
    }

    /**
     * Endpoint for specification #6B76B398
     *
     * Return the pagination metadata of the requester organizations filtered by the given role
     */
    @GetMapping("/pagination")
    fun searchPagination(
        @AuthenticationPrincipal client: RequestClient,
        @RequestParam role: UserOrganizationRole,
        request: HttpServletRequest,
    ) = ok {
        searchMyOrganizations(client, role, request).count()
    }
}
