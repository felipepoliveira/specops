package io.felipepoliveira.specops.features.useraccount

import io.felipepoliveira.specops.config.SupportedLanguage
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "user_account", indexes = [
    Index(columnList = "email", unique = true, name = "UI_email_AT_user_account"),
    Index(columnList = "uuid", unique = true, name = "UI_uuid_AT_user_account"),
])
class UserAccountModel(

    /**
     * When the account was created
     */
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    /**
     * The primary email of the user
     */
    @Column(name = "email", nullable = false, length = 255)
    @field:Email
    @field:NotBlank
    val email: String,

    /**
     * The encrypted password of the user account
     */
    @Column(name = "enc_password", nullable = false, length = 255)
    var encryptedPassword: String,

    /**
     * The primary key identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id : Long? = null,

    /**
     * The name identifier of the user account
     */
    @Column(name = "name", nullable = false, length = 80)
    @field:NotBlank
    @field:Size(min = 1, max = 80)
    var name: String,

    /**
     * The preferred language of the user account
     */
    @Column(name = "pref_lang", nullable = false, length = 80)
    @Enumerated(EnumType.STRING)
    val preferredLanguage: SupportedLanguage,

    /**
     * The unique identifier for entity
     */
    @Column(name = "uuid", nullable = false, updatable = false)
    val uuid: UUID,
)