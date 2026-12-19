package io.felipepoliveira.specops.api.features.auth

import com.auth0.jwt.exceptions.JWTVerificationException
import io.felipepoliveira.specops.api.components.BaseRestController
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.auth.dto.AuthenticateWithEmailAndPasswordDTO
import io.felipepoliveira.specops.api.features.auth.security.AuthenticationTokenAndPayload
import io.felipepoliveira.specops.api.features.auth.security.AuthenticationTokenProvider
import io.felipepoliveira.specops.api.features.auth.security.RefreshTokenAndPayload
import io.felipepoliveira.specops.api.features.auth.security.RefreshTokenProvider
import io.felipepoliveira.specops.api.features.auth.viewmodel.AuthenticationViewModel
import io.felipepoliveira.specops.api.features.auth.viewmodel.SessionViewModel
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.auth.RefreshTokenModel
import io.felipepoliveira.specops.features.auth.RefreshTokenService
import io.felipepoliveira.specops.features.auth.dto.CreateRefreshTokenDTO
import io.felipepoliveira.specops.features.auth.dto.RotateRefreshTokenDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.FindByEmailAndPasswordDTO
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Duration
import java.time.Instant
import java.util.UUID


@RestController
@RequestMapping("/api/auth")
class AuthController @Autowired constructor(
    private val authenticationTokenProvider: AuthenticationTokenProvider,
    private val refreshTokenProvider: RefreshTokenProvider,
    private val refreshTokenService: RefreshTokenService,
    private val userAccountService: UserAccountService
) : BaseRestController() {

    companion object {
        val AUTHENTICATION_TOKEN_DURATION: Duration = Duration.ofMinutes(15)
        val REFRESH_TOKEN_DURATION: Duration = Duration.ofDays(7)
    }

    private fun fetchRefreshTokenUsingPagination(
        requestClient: RequestClient,
        req: HttpServletRequest
    ): PaginationResult<RefreshTokenModel> {
        // extract pagination from request
        val paginationParams = paginationSearchParamsFromRequest(
            req,
            RefreshTokenService.PAGINATION_LIMIT
        )

        // prepare pagination query
        return refreshTokenService.findByUser(
            requestClient.userId(),
            paginationParams
        )
    }

    /**
     * Endpoint for specification #6358B316
     *
     * Permite que o ator realize login de uma conta Usuário Padrão no sistema
     */
    @PostMapping("/tokens/create-with-email-and-password")
    fun authenticateWithEmailAndPassword(
        @RequestBody dto: AuthenticateWithEmailAndPasswordDTO,
        request: HttpServletRequest,
    ) = ok {
        // authenticate the user using email and password
        val user = userAccountService.findByEmailAndPassword(
            FindByEmailAndPasswordDTO(email = dto.email, password = dto.password)
        )

        // issue the refresh token
        val createdRefreshToken = refreshTokenService.create(user, CreateRefreshTokenDTO(
            originalClientIpAddress = request.remoteAddr,
            sessionDuration = REFRESH_TOKEN_DURATION,
            userAgent = dto.userAgent,
        ))

        // issue the authentication token
        val authenticationTokenPayload = issueAuthenticationToken(createdRefreshToken.refreshToken)

        val refreshTokenPayload = refreshTokenProvider.issue(
            createdRefreshToken.refreshToken,
            roles = setOf(),
            authenticationCode = createdRefreshToken.authenticationCode,
            clientIpAddress = request.remoteAddr
        )

        AuthenticationViewModel(
            authentication = authenticationTokenPayload,
            refresh = refreshTokenPayload
        )
    }

    /**
     * Get the refresh token from client request data. if the refresh token is not present on the client requester
     * it will return null. If the refresh token is malformed, has an invalid signature, is expired or does not match
     * the expected claims a BusinessRuleException with INVALID_CREDENTIALS (HTTP 401) is thrown
     */
    private fun getRefreshToken(request: HttpServletRequest): RefreshTokenAndPayload? {
        // fetch the refresh token from header
        val authorizationHeader = request.getHeader("Authorization")
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null
        }

        val token = authorizationHeader.substring("Bearer ".length)
        try {
            return refreshTokenProvider.validate(token)
        } catch (e: JWTVerificationException) {
            throw BusinessRuleException(
                error = BusinessRuleError.INVALID_CREDENTIALS,
                message = "Invalid refresh token",
            )
        }

    }

    /**
     * Issue a new authentication token based on a given RefreshTokenModel
     */
    private fun issueAuthenticationToken(refreshToken: RefreshTokenModel): AuthenticationTokenAndPayload {
        val issuedAt = Instant.now()
        return authenticationTokenProvider.issue(
            refreshToken = refreshToken,
            issuedAt,
            issuedAt.plus(AUTHENTICATION_TOKEN_DURATION),
            roles = setOf()
        )
    }

    /**
     * Remove a session of the requester. When `uuid` is not provided the current session (the one associated with the
     * authentication token of the request) is removed
     */
    @DeleteMapping(value = ["/logout", "/logout/{uuid}"])
    fun logout(
        @PathVariable(required = false) uuid: UUID?,
        @AuthenticationPrincipal request: RequestClient,
    ) = ok {
        SessionViewModel(
            refreshTokenService.deleteSession(
                request.userId(),
                uuid ?: request.sessionId(),
            )
        )
    }


    /**
     * Endpoint for specification #BF496692
     *
     * Permite que aplicações cliente mantenham a conexão do usuário conectada gerando novos tokens de autenticação
     */
    @PostMapping("/refresh")
    fun refresh(
        request: HttpServletRequest,
    ): ResponseEntity<Any> {
        // return the refresh token from the request
        val refreshToken = getRefreshToken(request) ?:
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()

        // authenticate the refresh token and execute a rotation
        val rotatedRefreshToken = refreshTokenService.authenticateAndRotate(RotateRefreshTokenDTO(
            authenticationCode = refreshToken.payload.authenticationCode,
            sessionDuration = REFRESH_TOKEN_DURATION,
            sessionId = UUID.fromString(refreshToken.payload.sessionId)
        ))

        return ok {
            AuthenticationViewModel(
                authentication = issueAuthenticationToken(rotatedRefreshToken.refreshToken),
                refresh = refreshTokenProvider.issue(
                    rotatedRefreshToken.refreshToken,
                    roles = setOf(),
                    authenticationCode = rotatedRefreshToken.authenticationCode,
                    clientIpAddress = request.remoteAddr
                )
            )
        }
    }

    @GetMapping("/sessions")
    fun sessions(
        @AuthenticationPrincipal requestClient: RequestClient,
        request: HttpServletRequest,
    ) = ok {
        SessionViewModel.from(
            fetchRefreshTokenUsingPagination(requestClient, request).data()
        )
    }

}