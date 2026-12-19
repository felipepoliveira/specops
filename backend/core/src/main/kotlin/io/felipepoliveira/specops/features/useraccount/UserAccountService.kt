package io.felipepoliveira.specops.features.useraccount

import com.auth0.jwt.exceptions.JWTVerificationException
import io.felipepoliveira.specops.components.BaseService
import io.felipepoliveira.specops.components.PasswordSafetyProvider
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import io.felipepoliveira.specops.features.useraccount.dto.CreateUserAccountWithConfirmationTokenDTO
import io.felipepoliveira.specops.features.useraccount.dto.FindByEmailAndPasswordDTO
import io.felipepoliveira.specops.features.useraccount.dto.SendEmailConfirmationMailDTO
import io.felipepoliveira.specops.features.useraccount.dto.SendPasswordResetMailDTO
import io.felipepoliveira.specops.features.useraccount.dto.UpdatePasswordDTO
import io.felipepoliveira.specops.features.useraccount.dto.UpdateUserAccountDTO
import io.felipepoliveira.specops.features.useraccount.security.EmailConfirmationTokenProvider
import io.felipepoliveira.specops.features.useraccount.security.IssuedEmailConfirmationTokenPayload
import io.felipepoliveira.specops.features.useraccount.security.IssuedPasswordResetTokenPayload
import io.felipepoliveira.specops.features.useraccount.security.PasswordResetTokenProvider
import io.felipepoliveira.specops.utils.RandomString
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.SmartValidator
import java.time.Instant
import java.util.UUID

@Service
class UserAccountService @Autowired constructor(
    private val emailConfirmationTokenProvider: EmailConfirmationTokenProvider,
    private val passwordResetTokenProvider: PasswordResetTokenProvider,
    private val passwordSafetyProvider: PasswordSafetyProvider,
    private val userAccountDAO: UserAccountDAO,
    private val userAccountMail: UserAccountMail,
    validator: SmartValidator
) : BaseService(validator) {

    /**
     *  Busca uma conta de Usuário Padrão pelo seu UUID
     *
     *  @throws BusinessRuleException for:
     *  - **NOT_FOUND**: If there is no user account identified by the given UUID
     */
    fun assertFindByUuid(uuid: UUID): UserAccountModel {
        return userAccountDAO.findByUuid(uuid) ?: throw BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Could not find a user account identified by UUID: $uuid"
        )
    }

    /**
     * Service for specification #0A59BC1A
     *
     *  Permite que um usuário anônimo crie uma conta de Usuário Padrão na plataforma
     *
     *  @throws BusinessRuleException for:
     *  - **CONFLICT**: If the e-mail contained in token used to create the new account was already taken
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto / If the password on dto is considered unsafe
     *  - **FORBIDDEN**: If the provided token or verification code does not match
     */
    @Transactional
    fun createUserAccountWithConfirmationToken(dto: CreateUserAccountWithConfirmationTokenDTO): UserAccountModel {
        // check for validation result errors
        // and password safety
        val validationResult = validate(dto)
        if (!passwordSafetyProvider.isSafe(dto.password)) {
            validationResult.addError("password", "Provided password is considered unsafe")
        }

        // if there is a validation error, throw a exception
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // validate and decode the token
        val decodedToken: IssuedEmailConfirmationTokenPayload
        try {
            decodedToken = emailConfirmationTokenProvider.validate(dto.token, dto.verificationCode)
        } catch (e: JWTVerificationException) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "Invalid token or verification code provided"
            )
        }

        // check if email is still available to use
        if (userAccountDAO.findByEmail(decodedToken.payload.email) != null) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "Email is not available"
            )
        }

        // create a new user account and persist it in the database
        val user = UserAccountModel(
            createdAt = Instant.now(),
            email = decodedToken.payload.email,
            encryptedPassword = passwordSafetyProvider.encryptPasswordToString(dto.password),
            id = null,
            name = dto.name,
            preferredLanguage = dto.preferredLanguage,
            uuid = UUID.randomUUID(),
        )

        // the unique index on email still guards against concurrent requests that passed the check above
        userAccountDAO.persist(user)

        return user
    }

    /**
     * Service for specification #6358B316
     *
     *  Permite que o ator realize login de uma conta Usuário Padrão no sistema. Busca a conta de Usuário Padrão
     *  identificada pelo e-mail e senha informados
     *
     *  @throws BusinessRuleException for:
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto
     *  - **NOT_FOUND**: If there is no user account with the given e-mail or the given password does not match
     */
    fun findByEmailAndPassword(dto: FindByEmailAndPasswordDTO): UserAccountModel {

        // check for validation errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        val userNotFoundExcp = BusinessRuleException(
            error = BusinessRuleError.NOT_FOUND,
            message = "Can not find a user with the given credentials"
        )

        val user = userAccountDAO.findByEmail(dto.email) ?: throw userNotFoundExcp

        if (!passwordSafetyProvider.checkPassword(dto.password, user.encryptedPassword)) {
            throw userNotFoundExcp
        }

        return user

    }

    /**
     * Service for specification #F8358859
     *
     *  Permite que o ator envie um e-mail de confirmação de posse de um endereço de e-mail. Tal e-mail permite que o
     *  ator possa, por exemplo, criar uma conta de usuário padrão
     *
     *  @throws BusinessRuleException for:
     *  - **CONFLICT**: If the e-mail on dto already belongs to another user account
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto
     */
    fun sendEmailConfirmationMail(dto: SendEmailConfirmationMailDTO) {
        // validate the DTO
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // if there is already an account with the given email throw an error
        if (userAccountDAO.findByEmail(dto.email) != null) {
            throw BusinessRuleException(
                error = BusinessRuleError.CONFLICT,
                message = "Email is not available"
            )
        }

        // send the mail to the user
        userAccountMail.sendEmailConfirmationByTokenMail(
            userEmail = dto.email,
            lang = dto.language,
            verificationCode = RandomString.generate(
                8,
                RandomString.DIGITS + RandomString.UPPER_CASE_LATIN_LETTERS
            ),

            )
    }

    /**
     * Service for specification #0EA0C547
     *
     *  Permite o ator a enviar um e-mail de troca de senha. Caso o e-mail não pertença a uma conta de Usuário Padrão
     *  nenhum e-mail é enviado
     *
     *  @throws BusinessRuleException for:
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto
     */
    fun sendPasswordResetMail(dto: SendPasswordResetMailDTO) {
        // check for DTO errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // if the target user does not exist ignore
        val targetUser = userAccountDAO.findByEmail(dto.email) ?: return

        // send the password reset token by email. The token must identify the user by its UUID
        userAccountMail.sendPasswordResetByTokenMail(
            user = targetUser,
            lang = dto.language,
        )
    }

    /**
     *  Permite que o ator altere os dados de sua conta de Usuário Padrão
     *
     *  @throws BusinessRuleException for:
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto
     *  - **NOT_FOUND**: If the requester user account was not found
     */
    @Transactional
    fun update(requesterId: String, dto: UpdateUserAccountDTO): UserAccountModel {
        // check for DTO errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        //  update user data on the database and return user
        val requester = assertFindByUuid(UUID.fromString(requesterId))
        requester.name = dto.name
        userAccountDAO.update(requester)

        return requester
    }


    /**
     * Service for specification #22254D5B
     *
     *  Permite que o ator troque a senha de sua conta
     *
     *  @throws BusinessRuleException for:
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto / If the new password is the same as the current
     *  password / If the new password is considered unsafe
     *  - **FORBIDDEN**: If the provided current password does not match the requester password
     *  - **NOT_FOUND**: If the requester user account was not found
     */
    @Transactional
    fun updatePassword(requesterId: String, dto: UpdatePasswordDTO): UserAccountModel {
        // check for DTO errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // business rule data validation
        if (dto.currentPassword == dto.newPassword) {
            validationResult.addError("currentPassword", "Current password is same as new password")
        }
        if (!passwordSafetyProvider.isSafe(dto.newPassword)) {
            validationResult.addError("newPassword", "New password is considered unsafe")
        }
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // fetch the target user from database
        val requester = assertFindByUuid(UUID.fromString(requesterId))

        // if the current password provided does not match with the user throw an error
        if (!passwordSafetyProvider.checkPassword(dto.currentPassword, requester.encryptedPassword)) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "Invalid credentials"
            )
        }

        // update the requester password with the new password and update it on the database
        requester.encryptedPassword = passwordSafetyProvider.encryptPasswordToString(dto.newPassword)
        userAccountDAO.update(requester)

        return requester
    }

    /**
     *  Permite que o ator troque a senha de sua conta através do token enviado pelo e-mail de troca de senha
     *  (#0EA0C547)
     *
     *  @throws BusinessRuleException for:
     *  - **DATA_VALIDATION_RULES**: For data validation errors on dto / If the new password is considered unsafe
     *  - **FORBIDDEN**: If the provided token is invalid (bad signature, expired, not a password reset token or with
     *  a `userId` claim that is not a valid UUID)
     *  - **NOT_FOUND**: If the user account identified by the token was not found
     */
    @Transactional
    fun updatePasswordWithToken(dto: UpdatePasswordWithTokenDTO): UserAccountModel {
        // check for DTO errors
        val validationResult = validate(dto)
        if (validationResult.hasErrors()) {
            throw BusinessRuleException(validationResult)
        }

        // check if new password is unsafe
        if (!passwordSafetyProvider.isSafe(dto.newPassword)) {
            validationResult.addError("newPassword", "New password is considered insecure")
            throw BusinessRuleException(validationResult)
        }

        // validate and decode token. A token whose `userId` claim is not a valid UUID is also considered invalid
        val targetUserUuid: UUID
        try {
            val decodedToken: IssuedPasswordResetTokenPayload = passwordResetTokenProvider.validate(dto.token)
            targetUserUuid = UUID.fromString(decodedToken.payload.userId)
        } catch (e: Exception) {
            throw BusinessRuleException(
                error = BusinessRuleError.FORBIDDEN,
                message = "Invalid token"
            )
        }

        // fetch the user from token, update password on the database and return user
        val targetUser = assertFindByUuid(targetUserUuid)
        targetUser.encryptedPassword = passwordSafetyProvider.encryptPasswordToString(dto.newPassword)
        userAccountDAO.update(targetUser)

        return targetUser

    }

}