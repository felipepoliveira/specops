package io.felipepoliveira.specops.features.organizationmember

import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "organization_member", indexes = [
    Index(
        columnList = "organization_id, user_id",
        name = "UI_organization_id_AND_user_id_AT_organization_member",
        unique = true
    ),
    Index(columnList = "uuid", name = "UI_uuid_AT_organization_member", unique = true),
])
class OrganizationMemberModel(
    /**
     * When the organization member was included in the platform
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
     * The organization where the user is associated
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "organization_id",
        nullable = false,
        foreignKey = ForeignKey(name = "FK_organization_id_AT_organization_member")
    )
    val organization: OrganizationModel,

    /**
     * The roles granted to the organization member. May be empty
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "organization_member_roles",
        joinColumns = [JoinColumn(name = "member_id", nullable = false)],
        foreignKey = ForeignKey(name = "FK_member_id_AT_organization_member_roles")
    )
    @Column(name = "role", nullable = false, length = 64)
    @Enumerated(EnumType.STRING)
    var roles: Set<OrganizationMemberRole>,

    /**
     * The user account that turned into a organization member
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        foreignKey = ForeignKey(name = "FK_user_id_AT_organization_member")
    )
    val user: UserAccountModel,

    /**
     * Public UUID for OrganizationMemberInviteModel
     */
    @Column(name = "uuid", nullable = false, updatable = false)
    val uuid: UUID,
)