package io.felipepoliveira.specops.features.project

import io.felipepoliveira.specops.features.organization.OrganizationModel
import io.felipepoliveira.specops.features.projectmember.ProjectMemberModel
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
import jakarta.validation.constraints.Size
import org.jetbrains.annotations.NotNull
import java.time.Instant
import java.util.UUID

/**
 * A project is a work area to apply work resources
 */
@Entity
@Table(name = "project", indexes = [
    Index(name = "UI_uuid_AT_project", columnList = "uuid", unique = true),
    Index(name = "UI_organization_id_AND_name_AT_project", columnList = "organization_id, name", unique = true)
])
class ProjectModel(
    /**
     * When the project was created
     */
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    /**
     * The ID that serves as primary key for the entity
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,

    /**
     * Public name used to identify the project
     */
    @Column(name = "name", length = 120, nullable = false)
    @field:NotNull
    @field:Size(min = 1, max = 120)
    val name: String,

    /**
     * The owner of the organization
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "organization_id", nullable = false, foreignKey = ForeignKey(name = "FK_organization_id_AT_project"))
    val organization: OrganizationModel,

    /**
     * Serves as a public ID used to manipulate
     */
    @Column(name = "uuid", nullable = false)
    val uuid: UUID,

    /**
     * The members of the project. Inverse side of [ProjectMemberModel.project]
     */
    @OneToMany(mappedBy = "project", fetch = FetchType.LAZY)
    val members: MutableList<ProjectMemberModel> = mutableListOf(),
)