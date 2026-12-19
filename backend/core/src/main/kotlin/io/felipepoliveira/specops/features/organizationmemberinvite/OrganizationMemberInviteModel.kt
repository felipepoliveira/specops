package io.felipepoliveira.specops.features.organizationmemberinvite

import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberRole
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
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "organization_member_invite", indexes = [
    Index(
        columnList = "organization_id, email",
        name = "UI_organization_id_AND_email_AT_organization_member_invite",
        unique = true
    ),
    Index(columnList = "uuid", name = "UI_uuid_AT_organization_member_invite", unique = true),
])
class OrganizationMemberInviteModel(
    /**
     * When the invite was sent
     */
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    /**
     * The e-mail of the invite recipient
     */
    @Column(name = "email", nullable = false, length = 255)
    @field:Email
    @field:NotBlank
    @field:Size(max = 255)
    val email: String,

    /**
     * When the invite expires
     */
    @Column(name = "expires_at", nullable = false)
    val expiresAt: Instant,

    /**
     * ID for OrganizationMemberInviteModel
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /**
     * The organization the recipient will join when accepting the invite
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "organization_id",
        nullable = false,
        foreignKey = ForeignKey(name = "FK_organization_id_AT_organization_member_invite")
    )
    val organization: OrganizationModel,

    /**
     * The roles granted to the recipient when accepting the invite. May be empty
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "organization_member_invite_roles",
        joinColumns = [JoinColumn(name = "invitation_id", nullable = false)],
        foreignKey = ForeignKey(name = "FK_invitation_id_AT_organization_member_invite_roles")
    )
    @Column(name = "role", nullable = false, length = 64)
    @Enumerated(EnumType.STRING)
    val roles: Set<OrganizationMemberRole>,

    /**
     * The user account that sent the invite
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "sent_by_id",
        nullable = false,
        foreignKey = ForeignKey(name = "FK_sent_by_id_AT_organization_member_invite")
    )
    @field:NotNull
    val sentBy: UserAccountModel,

    /**
     * Public UUID for OrganizationMemberInviteModel
     */
    @Column(name = "uuid", nullable = false, updatable = false)
    val uuid: UUID,
)
