package io.felipepoliveira.specops.features.organization

import io.felipepoliveira.specops.components.DAO
import io.felipepoliveira.specops.dao.OrderDirection
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import java.util.UUID

interface OrganizationDAO : DAO<Long, OrganizationModel> {
    /**
     * Count how many OrganizationModel are owned by the given owner
     */
    fun countByOwner(owner: UserAccountModel): Long

    /**
     * Find a OrganizationModel identified by its public UUID
     */
    fun findByUuid(uuid: UUID): OrganizationModel?

    /**
     * Find a OrganizationModel identified by its owner and name
     */
    fun findByOwnerAndName(owner: UserAccountModel, name: String): OrganizationModel?

    /**
     * Search OrganizationModel using search criteria
     */
    fun searchByOwner(
        owner: UserAccountModel,
        criteria: SearchCriteria,
        paginationParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel>

    /**
     * Search OrganizationModel where the given user is a member, using search criteria
     */
    fun searchByMember(
        member: UserAccountModel,
        criteria: SearchCriteria,
        paginationParams: PaginationSearchParams
    ): PaginationResult<OrganizationModel>
}

data class SearchCriteria(
    /**
     * The query used for filters. Will be applied to fields:
     * - name
     */
    val query: String?,
    /**
     * The field used to apply order in searchs criteria
     */
    val orderField: OrderField?,
    /**
     * The order direction
     */
    val orderDirection: OrderDirection?,
) {

}

enum class OrderField {
    NAME
}
