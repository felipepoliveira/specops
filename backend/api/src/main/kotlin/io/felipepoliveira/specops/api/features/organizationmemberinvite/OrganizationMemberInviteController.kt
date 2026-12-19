package io.felipepoliveira.specops.api.features.organizationmemberinvite

import io.felipepoliveira.specops.api.components.BaseRestController
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.organizationmemberinvite.viewmodel.OrganizationMemberInviteViewModel
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.features.organizationmemberinvite.OrderField
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteService
import io.felipepoliveira.specops.features.organizationmemberinvite.SearchCriteria
import io.felipepoliveira.specops.features.organizationmemberinvite.dto.CreateOrganizationMemberInviteDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.utils.tryParseEnum
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

private fun searchCriteriaFromHttpRequest(request: HttpServletRequest) = SearchCriteria(
    query = request.getParameter("query"),
    orderDirection = tryParseEnum<OrderDirection>(request.getParameter("orderDirection")),
    orderField = tryParseEnum<OrderField>(request.getParameter("orderField"))
)

@RestController
@RequestMapping("/api/organizations/{organizationId}/member-invites")
class OrganizationBasedMemberInviteController @Autowired constructor(
    private val organizationMemberInviteService: OrganizationMemberInviteService
) : BaseRestController() {

    /**
     * Endpoint for specification #C1AD27E6
     *
     * Permite que o ator envie um convite
     */
    @PostMapping
    fun register(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable organizationId: UUID,
        @RequestBody dto: CreateOrganizationMemberInviteDTO
    ) = ok {
        OrganizationMemberInviteViewModel(
            organizationMemberInviteService.createOrganizationMemberInvite(
                requesterUuid = requestClient.userId(),
                organizationUuid = organizationId,
                dto = dto
            )
        )
    }

    /**
     * Endpoint for specification #C1195FB5
     *
     * Permite que ator visualize convites cadastrados em uma organização
     */
    @GetMapping
    fun search(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable organizationId: UUID,
        request: HttpServletRequest,
    ) = ok {
        OrganizationMemberInviteViewModel.from(
            organizationMemberInviteService.search(
                requesterUuid = requestClient.userId(),
                targetOrganizationUuid = organizationId,
                searchCriteria = searchCriteriaFromHttpRequest(request),
                paginationSearchParams = paginationSearchParamsFromRequest(request, OrganizationMemberInviteService.MAX_ITEMS_PER_PAGE),
            ).data()
        )
    }

    /**
     * Endpoint for specification #C1195FB5
     *
     * Return the pagination metadata of the organization member invites listing
     */
    @GetMapping("/pagination")
    fun searchPagination(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable organizationId: UUID,
        request: HttpServletRequest,
    ) = ok {
        organizationMemberInviteService.search(
            requesterUuid = requestClient.userId(),
            targetOrganizationUuid = organizationId,
            searchCriteria = searchCriteriaFromHttpRequest(request),
            paginationSearchParams = paginationSearchParamsFromRequest(request, OrganizationMemberInviteService.MAX_ITEMS_PER_PAGE),
        ).count()
    }
}

@RestController
@RequestMapping("/api/organization-member-invites")
class OrganizationMemberInviteController @Autowired constructor(
    private val organizationMemberInviteService: OrganizationMemberInviteService
) : BaseRestController() {

    /**
     * Endpoint for specification #8290984E
     *
     * Permite que o ator exclua um convite
     */
    @DeleteMapping("/{uuid}")
    fun delete(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable uuid: UUID,
    ) = ok {
        OrganizationMemberInviteViewModel(
            organizationMemberInviteService.delete(
                requestClient.userId(),
                uuid
            )
        )
    }

    /**
     * Endpoint for specification #C1195FB5
     *
     * Permite que ator visualize convites cadastrados em uma organização
     */
    @GetMapping("/{uuid}")
    fun fetch(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable uuid: UUID,
    ) = ok {
        OrganizationMemberInviteViewModel(
            organizationMemberInviteService.findByUuid(
                requestClient.userId(),
                uuid
            )
        )
    }

}