package io.felipepoliveira.specops.api.features.organizationmember

import io.felipepoliveira.specops.api.components.BaseRestController
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.organizationmember.viewmodel.OrganizationMemberViewModel
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationCount
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organizationmember.OrderField
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberService
import io.felipepoliveira.specops.features.organizationmember.SearchCriteria
import io.felipepoliveira.specops.features.organizationmember.dto.CreateOrganizationMemberByInviteTokenDTO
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
    orderField = tryParseEnum<OrderField>(request.getParameter("orderField")),
    orderDirection = tryParseEnum<OrderDirection>(request.getParameter("orderDirection")),
)

@RestController
@RequestMapping("/api/organizations/{organizationUuid}/members")
class OrganizationBasedMembersController @Autowired constructor(
    private val organizationMemberService: OrganizationMemberService,
) : BaseRestController() {

    /**
     * Endpoint for specification #EAA7FDE0
     *
     * Permite que o ator liste os membros de uma organização
     */
    @GetMapping
    fun search(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable("organizationUuid") organizationUuid: UUID,
        request: HttpServletRequest
    ) = ok<Collection<OrganizationMemberViewModel>> {
        OrganizationMemberViewModel.from(
            organizationMemberService.searchOrganizationMembers(
                requesterUuid = requestClient.userId(),
                targetOrganizationUuid = organizationUuid,
                searchCriteria = searchCriteriaFromHttpRequest(request),
                paginationSearchParams = paginationSearchParamsFromRequest(request, OrganizationService.MAX_SEARCH_ITEMS_PER_PAGE)
            ).data()
        )
    }

    /**
     * Endpoint for specification #EAA7FDE0
     *
     * Return the pagination metadata of the organization members listing
     */
    @GetMapping("/pagination")
    fun searchPagination(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable("organizationUuid") organizationUuid: UUID,
        request: HttpServletRequest
    ) = ok<PaginationCount> {
        organizationMemberService.searchOrganizationMembers(
            requesterUuid = requestClient.userId(),
            targetOrganizationUuid = organizationUuid,
            searchCriteria = searchCriteriaFromHttpRequest(request),
            paginationSearchParams = paginationSearchParamsFromRequest(request, OrganizationService.MAX_SEARCH_ITEMS_PER_PAGE)
        ).count()
    }
}

@RestController
@RequestMapping("/api/organization-members")
class OrganizationMemberController @Autowired constructor(
    private val organizationMemberService: OrganizationMemberService
) : BaseRestController() {

    /**
     * Endpoint for specification #F6AB3509
     *
     * Permite que o ator remova um membro da organização
     */
    @DeleteMapping("/{uuid}")
    fun delete(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable("uuid") uuid: UUID,
    ) = ok<OrganizationMemberViewModel> {
        OrganizationMemberViewModel(
            organizationMemberService.delete(requestClient.userId(), uuid)
        )
    }

    @GetMapping("/{uuid}")
    fun fetchByUuid(
        @AuthenticationPrincipal requestClient: RequestClient,
        @PathVariable("uuid") uuid: UUID,
    ) = ok<OrganizationMemberViewModel> {
        OrganizationMemberViewModel(
            organizationMemberService.findByUuid(requestClient.userId(), uuid)
        )
    }

    /**
     * Endpoint for specification #B8BA4312
     *
     * Permite que o ator ingresse em uma Organização como Membro de Organização através de um Convite de Membro de
     * Organização
     */
    @PostMapping("/by-invite-token")
    fun createByOrganizationMemberInviteToken(
        @AuthenticationPrincipal requestClient: RequestClient,
        @RequestBody dto: CreateOrganizationMemberByInviteTokenDTO
    ) = ok<OrganizationMemberViewModel> {
        OrganizationMemberViewModel(
            organizationMemberService.createByOrganizationMemberInviteToken(
                requestClient.userId(),
                dto = dto
            )
        )
    }

}