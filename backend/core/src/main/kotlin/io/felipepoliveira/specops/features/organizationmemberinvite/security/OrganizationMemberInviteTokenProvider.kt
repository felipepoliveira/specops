package io.felipepoliveira.specops.features.organizationmemberinvite.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTDecodeException
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.Statics
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.organizationmemberinvite.OrganizationMemberInviteModel
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

data class OrganizationMemberInviteTokenPayload(
    /**
     * The email that is being verified
     */
    val invitationId: UUID
)

data class IssuedOrganizationMemberInviteTokenPayload(
    /**
     * The issued token
     */
    val token: String,
    /**
     * The payload of the token
     */
    val payload: OrganizationMemberInviteTokenPayload
)

@Component
final class OrganizationMemberInviteTokenProvider(
    private val contextualBeans: ContextualBeans
) {

    companion object {
        const val INVITATION_ID = "invitationId"
        const val SUBJECT = "OrganizationMemberInviteToken/1.0"
    }

    /**
     * Generate a new email confirmation token
     */
    fun generate(
        invite: OrganizationMemberInviteModel
    ): IssuedOrganizationMemberInviteTokenPayload {
        val issuedAt = Instant.now()

        // expires at should not be before issuedAt date
        if (invite.expiresAt.isBefore(issuedAt)) {
            throw IllegalArgumentException("expiresAt should be in the after $issuedAt")
        }

        // the token will be signing appending 'verificationCode' with the token signature private key
        val token = JWT.create()
            .withClaim(INVITATION_ID, invite.uuid.toString())
            .withIssuedAt(issuedAt)
            .withExpiresAt(invite.expiresAt)
            .withIssuer(Statics.TOKEN_ISSUER)
            .withSubject(SUBJECT)
            .sign(Algorithm.HMAC512(contextualBeans.getTokenSignaturePrivateKey()))

        return IssuedOrganizationMemberInviteTokenPayload(
            token = token,
            payload = OrganizationMemberInviteTokenPayload(
                invitationId = invite.uuid
            )
        )
    }

    /**
     * Validate the using the system token signature private key and appending the given `verificationCode`
     */
    fun validate(token: String): IssuedOrganizationMemberInviteTokenPayload {
        try {
            // decode the given token
            val decodedJwt = JWT.decode(token)

            // validate the token signature
            JWT.require(Algorithm.HMAC512(
                contextualBeans.getTokenSignaturePrivateKey())
            )
                .build().verify(token)

            return IssuedOrganizationMemberInviteTokenPayload(
                token = token,
                payload = OrganizationMemberInviteTokenPayload(
                    invitationId = UUID.fromString(decodedJwt.getClaim(INVITATION_ID).asString()),
                )
            )
        } catch (e: JWTDecodeException) {
            throw BusinessRuleException(
                error = BusinessRuleError.INVALID_CREDENTIALS,
                message = "Invalid JWT provided",
            )
        }
    }
}