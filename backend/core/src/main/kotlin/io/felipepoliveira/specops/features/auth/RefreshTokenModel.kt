package io.felipepoliveira.specops.features.auth

import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import jakarta.persistence.Column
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
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.data.web.JsonPath
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "refresh_token", indexes = [
    Index(columnList = "expires_at", name = "IDX_expires_at_AT_refresh_token"),
    Index(columnList = "session_id", name = "UI_session_id_AT_refresh_token", unique = true),
])
class RefreshTokenModel(
    /**
     * The current encrypted authentication code associated in the session
     */
    @Column(name = "current_enc_auth_code", nullable = false, length = 255)
    var currentEncryptedAuthenticationCode: String,

    /**
     * When the session will expire
     */
    @Column(name = "expires_at", nullable = false)
    var expiresAt: Instant,

    /**
     * The refresh token id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,

    /**
     * When the refresh token was issued
     */
    @Column(name = "issued_at", nullable = false)
    @field:NotNull
    var issuedAt: Instant,

    /**
     * The previous encrypted authentication code associated in the session
     */
    @Column(name = "previous_enc_auth_code", nullable = true, length = 255)
    var previousEncryptedAuthenticationCode: String?,

    /**
     * The session UUID
     */
    @Column(name = "session_id", nullable = false)
    @field:NotNull
    val sessionId: UUID,

    /**
     * The associated user owner of the refresh token
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false, foreignKey = ForeignKey(name = "FK_user_id_AT_refresh_token"))
    @field:NotNull
    val user: UserAccountModel,

    /**
     * The original client IP address that originated this refresh token
     */
    @Column(name = "original_client_ip_address", nullable = true, length = 120)
    @field:Size(max = 120)
    val originalClientIpAddress: String?,

    /**
     * The type of user agent used in the refresh token creation
     */
    @Column(name = "user_agent_type", nullable = true)
    @Enumerated(EnumType.STRING)
    val userAgentType: UserAgentType,

    /**
     * The user agent name
     */
    @Column(name = "user_agent_name", nullable = true, length = 255)
    @field:Size(max = 255)
    val userAgentName: String?,
)