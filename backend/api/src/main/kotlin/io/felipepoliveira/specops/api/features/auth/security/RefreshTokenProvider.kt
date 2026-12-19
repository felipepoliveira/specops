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

data class RefreshTokenPayload(
    /**
     * The authentication code
     */
    val authenticationCode: String,
    /**
     * The IP address associated
     */
    val originalClientIpAddress: String,
    /**
     * The roles associated in the refresh token
     */
    val roles: Set<ClientRole>,
    /**
     * The session ID associated with the token
     */
    val sessionId: String,
    /**
     * The user identification
     */
    val userId: String,
)

data class RefreshTokenAndPayload(
    /**
     * The issued token
     */
    val token: String,
    /**
     * The payload associated with the token
     */
    val payload: RefreshTokenPayload
)


@Component
class RefreshTokenProvider @Autowired constructor(
    private val contextualBeans: ContextualBeans
) {

    companion object {
        /**
         * JWT Claim: `authCode`
         */
        const val CLAIM_AUTH_CODE = "authCode"
        /**
         * JWT Claim: `originalClientIpAddress`
         */
        const val CLAIM_ORIGINAL_CLIENT_IP_ADDRESS = "originalClientIpAddress"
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

        const val SUBJECT = "RefreshToken/1.0"
    }

    fun issue(
        refreshToken: RefreshTokenModel,
        roles: Set<ClientRole>,
        authenticationCode: String,
        clientIpAddress: String): RefreshTokenAndPayload {
        val token = JWT
            .create()
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .withIssuedAt(refreshToken.issuedAt)
            .withExpiresAt(refreshToken.expiresAt)
            .withClaim(CLAIM_AUTH_CODE, authenticationCode)
            .withClaim(CLAIM_ORIGINAL_CLIENT_IP_ADDRESS, clientIpAddress)
            .withArrayClaim(CLAIM_ROLES, roles.map { it.name }.toTypedArray())
            .withClaim(CLAIM_SESSION_ID, refreshToken.sessionId.toString())
            .withClaim(CLAIM_USER_ID, refreshToken.user.uuid.toString())
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))

        return RefreshTokenAndPayload(
            token = token,
            payload = RefreshTokenPayload(
                authenticationCode,
                originalClientIpAddress = clientIpAddress,
                roles = roles,
                userId = refreshToken.user.uuid.toString(),
                sessionId = refreshToken.sessionId.toString(),
            )
        )
    }

    fun validate(token: String): RefreshTokenAndPayload {
        // decode and validate
        val decoded = JWT.decode(token)
        JWT.require(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))
            .withSubject(SUBJECT)
            .withIssuer(Statics.TOKEN_ISSUER)
            .withClaimPresence(CLAIM_ROLES)
            .withClaimPresence(CLAIM_USER_ID)
            .build()
            .verify(decoded)

        return RefreshTokenAndPayload(
            token = token,
            payload = RefreshTokenPayload(
                authenticationCode = decoded.getClaim(CLAIM_AUTH_CODE).asString(),
                originalClientIpAddress = decoded.getClaim(CLAIM_ORIGINAL_CLIENT_IP_ADDRESS).asString(),
                roles = decodeRoles(decoded.getClaim(CLAIM_ROLES)),
                sessionId = decoded.getClaim(CLAIM_SESSION_ID).asString(),
                userId = decoded.getClaim(CLAIM_USER_ID).asString(),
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