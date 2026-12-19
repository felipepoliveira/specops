package io.felipepoliveira.specops.api.config

import com.auth0.jwt.exceptions.JWTVerificationException
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.auth.security.AuthenticationTokenAndPayload
import io.felipepoliveira.specops.api.features.auth.security.AuthenticationTokenProvider
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

/**
 * [RequestClient] implementation built from a validated authentication token
 */
data class AuthenticationTokenRequestClient(
    private val sessionId: UUID,
    private val userId: UUID,
    val authenticationToken: AuthenticationTokenAndPayload,
) : RequestClient {
    override fun userId(): UUID = userId
    override fun sessionId(): UUID = sessionId
}

/**
 * Authenticate the request using the authentication token provided by the `Authorization: Bearer` header
 * or by the [AUTHENTICATION_COOKIE_NAME] cookie. The header has precedence over the cookie.
 *
 * When no token is provided or the token is invalid the request proceeds unauthenticated, letting
 * the authorization rules in [SecurityConfiguration] decide if the request is allowed
 */
class AuthenticationFilter(
    private val authenticationTokenProvider: AuthenticationTokenProvider,
) : OncePerRequestFilter() {

    companion object {
        /**
         * Name of the cookie that may carry the authentication token
         */
        const val AUTHENTICATION_COOKIE_NAME = "specops_auth"

        private const val BEARER_PREFIX = "Bearer "
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        if (SecurityContextHolder.getContext().authentication == null) {
            resolveToken(request)?.let { token -> authenticate(token, request) }
        }

        filterChain.doFilter(request, response)
    }

    /**
     * Return the authentication token from the `Authorization` header or, if absent, from the authentication cookie
     */
    private fun resolveToken(request: HttpServletRequest): String? {
        val authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION)
        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            return authorizationHeader.substring(BEARER_PREFIX.length).trim().ifBlank { null }
        }

        return request.cookies
            ?.firstOrNull { it.name == AUTHENTICATION_COOKIE_NAME }
            ?.value
            ?.ifBlank { null }
    }

    private fun authenticate(token: String, request: HttpServletRequest) {
        val requestClient = try {
            val validated = authenticationTokenProvider.validate(token)
            AuthenticationTokenRequestClient(
                sessionId = UUID.fromString(validated.payload.sessionId),
                userId = UUID.fromString(validated.payload.userId),
                authenticationToken = validated,
            )
        } catch (e: JWTVerificationException) {
            logger.debug("Invalid authentication token: ${e.message}")
            return
        } catch (e: IllegalArgumentException) {
            logger.debug("Invalid user id in authentication token: ${e.message}")
            return
        }

        val authorities = requestClient.authenticationToken.payload.roles.map { SimpleGrantedAuthority("ROLE_${it.name}") }
        val authentication = UsernamePasswordAuthenticationToken(requestClient, token, authorities).apply {
            details = WebAuthenticationDetailsSource().buildDetails(request)
        }

        SecurityContextHolder.getContext().authentication = authentication
    }
}
