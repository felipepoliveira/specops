package io.felipepoliveira.specops.features.useraccount.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.Statics
import org.springframework.stereotype.Component
import java.time.Instant

data class EmailConfirmationTokenPayload(
    /**
     * The email that is being verified
     */
    val email: String,
    /**
     * When the session will start
     */
    val issuedAt: Instant,
    /**
     * When the session will end
     */
    val expiresAt: Instant
)

data class IssuedEmailConfirmationTokenPayload(
    /**
     * The issued token
     */
    val token: String,
    /**
     * The payload of the token
     */
    val payload: EmailConfirmationTokenPayload
)

@Component
final class EmailConfirmationTokenProvider(
    private val contextualBeans: ContextualBeans
) {

    companion object {
        const val CLAIM_EMAIL = "email"
        const val SUBJECT = "EmailConfirmationToken/1.0"
    }

    /**
     * Generate a new email confirmation token (#F8358859). The token is signed only with the system token signature
     * private key and is the sole proof of ownership of the given e-mail
     */
    fun generate(
        email: String, expiresAt: Instant
    ): IssuedEmailConfirmationTokenPayload {
        val issuedAt = Instant.now()

        // expires at should not be before issuedAt date
        if (expiresAt.isBefore(issuedAt)) {
            throw IllegalArgumentException("expiresAt should be in the after $issuedAt")
        }

        // the token is signed with the system token signature private key
        val token = JWT.create()
            .withClaim(CLAIM_EMAIL, email)
            .withIssuedAt(issuedAt)
            .withExpiresAt(expiresAt)
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))

        return IssuedEmailConfirmationTokenPayload(
            token = token,
            payload = EmailConfirmationTokenPayload(
                email = email,
                issuedAt = issuedAt,
                expiresAt = expiresAt
            )
        )
    }

    /**
     * Validate the token signature (system token signature private key), expiration, issuer and subject (#0A59BC1A)
     *
     * @throws com.auth0.jwt.exceptions.JWTVerificationException if the token is malformed, expired or invalid
     */
    fun validate(token: String): IssuedEmailConfirmationTokenPayload {
        // decode the given token
        val decodedJwt = JWT.decode(token)

        // validate the token signature, issuer and subject. Other tokens signed with the same key (e.g. the
        // password reset or authentication tokens) must not be accepted as email confirmation tokens
        JWT.require(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .withClaimPresence(CLAIM_EMAIL)
            .build().verify(token)

        return IssuedEmailConfirmationTokenPayload(
            token = token,
            payload = EmailConfirmationTokenPayload(
                email = decodedJwt.getClaim(CLAIM_EMAIL).asString(),
                issuedAt = decodedJwt.issuedAtAsInstant,
                expiresAt = decodedJwt.expiresAtAsInstant
            )
        )
    }
}