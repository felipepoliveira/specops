package io.felipepoliveira.specops.api.features.organization

import io.felipepoliveira.specops.api.components.BaseRestController
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.organization.viewmodel.OrganizationViewModel
import io.felipepoliveira.specops.features.organization.OrganizationService
import io.felipepoliveira.specops.features.organization.dto.CreateOrganizationDTO
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/organizations")
class OrganizationController @Autowired constructor(
    private val organizationService: OrganizationService
) : BaseRestController() {

    /**
     * Endpoint for specification #95634EE1
     *
     * Permite que o ator crie uma organização em que ele seja dono
     */
    @PostMapping
    fun createOrganization(
        @AuthenticationPrincipal client: RequestClient,
        @RequestBody dto: CreateOrganizationDTO,
    ) = ok {
        OrganizationViewModel(
            organizationService.createOrganization(client.userId(), dto)
        )
    }
}