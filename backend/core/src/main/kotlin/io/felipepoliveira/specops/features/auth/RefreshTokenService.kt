package io.felipepoliveira.specops.features.auth

import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.dao.PaginationResult
import io.felipepoliveira.specops.dao.PaginationSearchParams
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.auth.dto.CreateRefreshTokenDTO
import io.felipepoliveira.specops.features.auth.dto.CreatedRefreshTokenDTO
import io.felipepoliveira.specops.features.auth.dto.RotateRefreshTokenDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.utils.RandomString
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.SmartValidator
import java.time.Instant
import java.util.UUID

@Service
class RefreshTokenService @Autowired constructor(
    private val passwordSafetyProvider: PasswordSafetyProvider,
    private val refreshTokenDAO: RefreshTokenDAO,
    private val userAccountService: UserAccountService,
    smartValidator: SmartValidator
) : BaseService(smartValidator) {

    companion object {
        const val PAGINATION_LIMIT = 30
    }

    /**
     * Service for specification #BF496692
     *
     * Permite que aplicações cliente mantenham a conexão do usuário conectada gerando novos tokens de autenticação.
     * Autentica a sessão de refresh token identificada pelo `sessionId` e rotaciona o seu código de autenticação,
     * invalidando o código anterior e renovando a data de expiração da sessão
     *
     * @throws BusinessRuleException for:
     * - **INVALID_CREDENTIALS**: If there is no refresh token session identified by the given session ID / If the
     * session is expired / If the given authentication code does not match the current authentication code of the
     * session
     */
    @Transactional
    fun authenticateAndRotate(dto: RotateRefreshTokenDTO): CreatedRefreshTokenDTO {
        val invalidCredentialsExcp = BusinessRuleException(
            error = BusinessRuleError.INVALID_CREDENTIALS,
            message = "Invalid refresh token"
        )
        // Find the refresh token identified by the session ID
        val refreshToken = refreshTokenDAO.findBySessionId(dto.sessionId) ?: throw invalidCredentialsExcp

        // an expired session can not be used to authenticate
        if (!refreshToken.expiresAt.isAfter(Instant.now())) {
            throw invalidCredentialsExcp
        }

        // validate the given authentication code
        val isAuthenticationCodeValid = passwordSafetyProvider.checkPassword(
            dto.authenticationCode,
            refreshToken.currentEncryptedAuthenticationCode
        )

        // If the authentication code does not match remove all sessions with the session ID
        if (!isAuthenticationCodeValid) {
            refreshTokenDAO.deleteAllFromSessionId(refreshToken.sessionId)
            throw invalidCredentialsExcp
        }

        // generate a new authentication code so it will be used as the current authentication code
        val newAuthCode = RandomString.generate(
            length = 64,
            seed = RandomString.UPPER_CASE_LATIN_LETTERS + RandomString.LOWER_CASE_LATIN_LETTERS + RandomString.DIGITS
        )

        // rotate the authentication code
        refreshToken.previousEncryptedAuthenticationCode = refreshToken.currentEncryptedAuthenticationCode
        refreshToken.currentEncryptedAuthenticationCode = passwordSafetyProvider.encryptPasswordToString(
            newAuthCode
        )
        refreshToken.issuedAt = Instant.now()
        refreshToken.expiresAt = refreshToken.issuedAt + dto.sessionDuration

        // update the refresh token in the database
        refreshTokenDAO.deleteAllExpired()
        refreshTokenDAO.update(refreshToken)

        return CreatedRefreshTokenDTO(
            refreshToken = refreshToken,
            authenticationCode = newAuthCode
        )
    }

    /**
     * Service for specification #D298B5DA
     *
     * Cria um token do tipo refresh token que deve ser armazenado de forma segura no dispositivo do usuário. Através
     * deste token será possível emitir novos tokens de autenticação (ETS#70F393E8) para o usuário sem que ele insira
     * credenciais. A sessão do refresh token é persistida no banco de dados
     *
     * @throws BusinessRuleException for:
     * - **DATA_VALIDATION_RULES**: For data validation errors on dto
     */
    @Transactional
    fun create(user: UserAccountModel, dto: CreateRefreshTokenDTO): CreatedRefreshTokenDTO {

        // validate DTO
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // setup new refresh token model data
        val authCode = RandomString.generate(
            length = 64,
            seed = RandomString.UPPER_CASE_LATIN_LETTERS + RandomString.LOWER_CASE_LATIN_LETTERS + RandomString.DIGITS
        )
        val issuedAt = Instant.now()

        val refreshToken = RefreshTokenModel(
            currentEncryptedAuthenticationCode = passwordSafetyProvider.encryptPasswordToString(authCode),
            issuedAt = issuedAt,
            expiresAt = issuedAt.plus(dto.sessionDuration),
            id = null,
            previousEncryptedAuthenticationCode = null,
            sessionId = UUID.randomUUID(),
            user = user,
            userAgentName = dto.userAgent?.name,
            userAgentType = dto.userAgent?.type ?: UserAgentType.UNKNOWN,
            originalClientIpAddress = dto.originalClientIpAddress,
        )
        refreshTokenDAO.deleteAllExpired()
        refreshTokenDAO.persist(refreshToken)

        return CreatedRefreshTokenDTO(
            authenticationCode = authCode,
            refreshToken = refreshToken,
        )
    }

    /**
     * Remove a sessão de refresh token identificada pelo `sessionId`, desde que pertença ao Usuário Padrão
     * solicitante. Após a remoção a sessão não pode mais ser utilizada para emitir novos tokens de autenticação
     *
     * @throws BusinessRuleException for:
     * - **FORBIDDEN**: If the session identified by the given session ID does not belong to the requester
     * - **NOT_FOUND**: If there is no user account identified by the given requester UUID / If there is no refresh
     * token session identified by the given session ID
     */
    @Transactional
    fun deleteSession(requesterUuid: UUID, sessionId: UUID): RefreshTokenModel {
        // fetch entities by id
        val requester = userAccountService.assertFindByUuid(requesterUuid)
        val sessionToDelete = findBySessionId(sessionId)

        // can not delete a session that is not owner by the given user
        if (requester.id != sessionToDelete.user.id) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "You can not delete refresh token service identified by sessionId: $sessionId"
            )
        }

        // remove from the database
        refreshTokenDAO.delete(sessionToDelete)
        return sessionToDelete
    }

    /**
     * Busca a sessão de refresh token identificada pelo `sessionId`
     *
     * @throws BusinessRuleException for:
     * - **NOT_FOUND**: If there is no refresh token session identified by the given session ID
     */
    fun findBySessionId(sessionId: UUID): RefreshTokenModel {
        return refreshTokenDAO.findBySessionId(sessionId) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Could not identify refresh token by sessionId: $sessionId"
        )
    }

    /**
     * Busca, de forma paginada, as sessões de refresh token pertencentes ao Usuário Padrão solicitante
     *
     * @throws BusinessRuleException for:
     * - **NOT_FOUND**: If there is no user account identified by the given requester UUID
     */
    fun findByUser(
        requesterUserUuid: UUID,
        paginationSearchParams: PaginationSearchParams
    ): PaginationResult<RefreshTokenModel> {
        val requester = userAccountService.assertFindByUuid(requesterUserUuid)

        return refreshTokenDAO.findByUser(requester, paginationSearchParams)
    }
}