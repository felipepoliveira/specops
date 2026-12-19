package io.felipepoliveira.specops.api.features.auth.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.auth0.jwt.interfaces.Claim
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.Statics
import io.felipepoliveira.specops.features.auth.RefreshTokenModel
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import java.time.Instant

data class AuthenticationTokenPayload(
    /**
     * The associated roles for the authentication payload
     */
    val roles: Set<ClientRole>,
    /**
     * The session ID associated with the authentication token
     */
    val sessionId: String,
    /**
     * The user identification
     */
    val userId: String,
)

data class AuthenticationTokenAndPayload(
    /**
     * The issued token
     */
    val token: String,
    /**
     * The payload associated with the token
     */
    val payload: AuthenticationTokenPayload
)


@Component
class AuthenticationTokenProvider @Autowired constructor(
    private val contextualBeans: ContextualBeans
) {

    companion object {
        /**
         * JWT Claim: `roles`
         */
        const val CLAIM_ROLES = "roles"

        /**
         * JWT Claim: `sessionId`
         */
        const val CLAIM_SESSION_ID = "sessionId"

        /**
         * JWT Claim: `userId`
         */
        const val CLAIM_USER_ID = "userId"

        const val SUBJECT = "AuthenticationToken/1.0"
    }

    /**
     * Implementation of specification #70F393E8
     *
     * Cria um token de autenticação para um Usuário Padrão
     */
    fun issue(refreshToken: RefreshTokenModel, issuedAt: Instant, expiresAt: Instant, roles: Set<ClientRole>): AuthenticationTokenAndPayload {
        // set issued at
        if (expiresAt.isBefore(issuedAt)) {
            throw IllegalArgumentException("expiresAt $expiresAt is before issue at $issuedAt")
        }

        val token = JWT
            .create()
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .withIssuedAt(issuedAt)
            .withExpiresAt(expiresAt)
            .withArrayClaim(CLAIM_ROLES, roles.map { it.name }.toTypedArray())
            .withClaim(CLAIM_SESSION_ID, refreshToken.sessionId.toString())
            .withClaim(CLAIM_USER_ID, refreshToken.user.uuid.toString())
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))

        return AuthenticationTokenAndPayload(
            token = token,
            payload = AuthenticationTokenPayload(
                userId = refreshToken.user.uuid.toString(),
                roles = roles,
                sessionId = refreshToken.sessionId.toString(),
            )
        )
    }

    fun validate(token: String): AuthenticationTokenAndPayload {
        // decode and validate
        val decoded = JWT.decode(token)
        JWT.require(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))
            .withSubject(SUBJECT)
            .withIssuer(Statics.TOKEN_ISSUER)
            .withClaimPresence(CLAIM_ROLES)
            .withClaimPresence(CLAIM_USER_ID)
            .build()
            .verify(decoded)

        return AuthenticationTokenAndPayload(
            token = token,
            payload = AuthenticationTokenPayload(
                userId = decoded.getClaim(CLAIM_USER_ID).asString(),
                roles = decodeRoles(decoded.getClaim(CLAIM_ROLES)),
                sessionId = decoded.getClaim(CLAIM_SESSION_ID).asString()
            )
        )
    }

    /**
     * Decode the `roles` claim into a set of [ClientRole]. Role names not present in
     * [ClientRole] (e.g. removed in a newer version) are ignored
     */
    private fun decodeRoles(claim: Claim): Set<ClientRole> {
        val roleNames = claim.asList(String::class.java)
            ?: throw JWTVerificationException("Claim '$CLAIM_ROLES' must be an array of strings")

        return roleNames
            .mapNotNull { name -> ClientRole.entries.find { it.name == name } }
            .toSet()
    }
}