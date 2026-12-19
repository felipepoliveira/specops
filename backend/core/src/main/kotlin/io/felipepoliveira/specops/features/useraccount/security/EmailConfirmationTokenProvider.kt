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
     * Generate a new email confirmation token
     */
    fun generate(
        email: String, verificationCode: String, expiresAt: Instant
    ): IssuedEmailConfirmationTokenPayload {
        val issuedAt = Instant.now()

        // expires at should not be before issuedAt date
        if (expiresAt.isBefore(issuedAt)) {
            throw IllegalArgumentException("expiresAt should be in the after $issuedAt")
        }

        // the token will be signing appending 'verificationCode' with the token signature private key
        val token = JWT.create()
            .withClaim(CLAIM_EMAIL, email)
            .withIssuedAt(issuedAt)
            .withExpiresAt(expiresAt)
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey() + verificationCode))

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
     * Validate the using the system token signature private key and appending the given `verificationCode`
     */
    fun validate(token: String, verificationCode: String): IssuedEmailConfirmationTokenPayload {
        // decode the given token
        val decodedJwt = JWT.decode(token)

        // validate the token signature
        JWT.require(Algorithm.HMAC512(
            contextualBeans.getTokenSignaturePrivateKey() + verificationCode)
        )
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