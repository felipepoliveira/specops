package io.felipepoliveira.specops.features.useraccount.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.Statics
import org.springframework.stereotype.Component
import java.time.Instant

data class PasswordResetTokenPayload(
    /**
     * The userId that requested the password reset process
     */
    val userId: String,
    /**
     * When the session will start
     */
    val issuedAt: Instant,
    /**
     * When the session will end
     */
    val expiresAt: Instant
)

data class IssuedPasswordResetTokenPayload(
    /**
     * The issued token
     */
    val token: String,
    /**
     * The payload of the token
     */
    val payload: PasswordResetTokenPayload
)

@Component
final class PasswordResetTokenProvider(
    private val contextualBeans: ContextualBeans
) {

    companion object {
        const val CLAIM_USER_ID = "userId"
        const val SUBJECT = "PasswordResetToken/1.0"
    }

    /**
     * Generate a new email confirmation token
     */
    fun generate(
        userId: String, expiresAt: Instant
    ): IssuedPasswordResetTokenPayload {
        val issuedAt = Instant.now()

        // expires at should not be before issuedAt date
        if (expiresAt.isBefore(issuedAt)) {
            throw IllegalArgumentException("expiresAt should be in the after $issuedAt")
        }

        // the token will be signing appending 'verificationCode' with the token signature private key
        val token = JWT.create()
            .withClaim(CLAIM_USER_ID, userId)
            .withIssuedAt(issuedAt)
            .withExpiresAt(expiresAt)
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))

        return IssuedPasswordResetTokenPayload(
            token = token,
            payload = PasswordResetTokenPayload(
                userId = userId,
                issuedAt = issuedAt,
                expiresAt = expiresAt
            )
        )
    }

    /**
     * Validate the using the system token signature private key and appending the given `verificationCode`
     */
    fun validate(token: String): IssuedPasswordResetTokenPayload {
        // decode the given token
        val decodedJwt = JWT.decode(token)

        // validate the token signature, issuer and subject. Other tokens signed with the same key (e.g. the
        // authentication token, which also carries a `userId` claim) must not be accepted as password reset tokens
        JWT.require(Algorithm.HMAC512(
            contextualBeans.getTokenSignaturePrivateKey())
        )
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .withClaimPresence(CLAIM_USER_ID)
            .build().verify(token)

        return IssuedPasswordResetTokenPayload(
            token = token,
            payload = PasswordResetTokenPayload(
                userId = decodedJwt.getClaim(CLAIM_USER_ID).asString(),
                issuedAt = decodedJwt.issuedAtAsInstant,
                expiresAt = decodedJwt.expiresAtAsInstant
            )
        )
    }
}