package io.felipepoliveira.specops.features.organization

import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "organization", indexes = [
    Index(columnList = "owner_id, name", name = "UI_owner_id_AND_name_AT_organization", unique = true),
    Index(columnList = "uuid", name = "UI_uuid_AT_organization", unique = true),
])
class OrganizationModel(
    /**
     * When the organization was created
     */
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    /**
     * ID for OrganizationModel
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /**
     * The name identifier for organization
     */
    @Column(name = "name", nullable = false, length = 80)
    @field:NotBlank
    @field:Size(min = 3, max = 80)
    var name: String,

    /**
     * The owner of the organization
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false, foreignKey = ForeignKey(name = "FK_owner_id_AT_organization"))
    @field:NotNull
    val owner: UserAccountModel,

    /**
     * Public UUID for OrganizationModel
     */
    @Column(name = "uuid", nullable = false)
    val uuid: UUID,

    /**
     * The members of the organization. Inverse side of [OrganizationMemberModel.organization]
     */
    @OneToMany(mappedBy = "organization", fetch = FetchType.LAZY)
    val members: MutableList<OrganizationMemberModel> = mutableListOf(),
)