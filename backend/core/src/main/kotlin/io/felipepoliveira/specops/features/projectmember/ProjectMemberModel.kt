package io.felipepoliveira.specops.features.projectmember

import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.organizationmember.OrganizationMemberModel
import io.felipepoliveira.specops.features.project.ProjectModel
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
import org.hibernate.annotations.OnDelete
import org.hibernate.annotations.OnDeleteAction
import org.jetbrains.annotations.NotNull
import java.util.UUID

@Entity
@Table(name = "project_member", indexes = [
    Index(name = "UI_organization_member_id_AND_project_id_AT_project_member", columnList = "project_member_id", unique = true)
])
class ProjectMemberModel(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,

    @OnDelete(action = OnDeleteAction.CASCADE)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
        name = "organization_member_id",
        nullable = false,
        foreignKey = ForeignKey(name = "FK_organization_member_id_AT_project_member")
    )
    val member: OrganizationMemberModel,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "project_id",
        nullable = false,
        foreignKey = ForeignKey(name = "FK_project_id_AT_project_member")
    )
    val project: ProjectModel,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "project_member_roles",
        joinColumns = [JoinColumn(name = "member_id", nullable = false)],
        foreignKey = ForeignKey(name = "FK_member_id_AT_project_member_roles")
    )
    @Column(name = "role", nullable = false, length = 64)
    @Enumerated(EnumType.STRING)
    var roles: Set<ProjectMemberRole>,

    @Column(name = "uuid", nullable = false)
    @field:NotNull
    val uuid: UUID,
)