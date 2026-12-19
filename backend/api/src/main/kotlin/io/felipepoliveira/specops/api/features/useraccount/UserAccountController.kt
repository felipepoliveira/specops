package io.felipepoliveira.specops.api.features.useraccount

import io.felipepoliveira.specops.api.components.BaseRestController
import io.felipepoliveira.specops.api.components.RequestClient
import io.felipepoliveira.specops.api.features.useraccount.viewmodel.UserAccountViewModel
import io.felipepoliveira.specops.features.useraccount.UpdatePasswordWithTokenDTO
import io.felipepoliveira.specops.features.useraccount.UserAccountService
import io.felipepoliveira.specops.features.useraccount.dto.CreateUserAccountWithConfirmationTokenDTO
import io.felipepoliveira.specops.features.useraccount.dto.SendEmailConfirmationMailDTO
import io.felipepoliveira.specops.features.useraccount.dto.SendPasswordResetMailDTO
import io.felipepoliveira.specops.features.useraccount.dto.UpdatePasswordDTO
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/user-accounts")
class UserAccountController @Autowired constructor(
    private val userAccountService: UserAccountService
) : BaseRestController(){

    /**
     * Endpoint for specification #0A59BC1A (anonymous)
     *
     * Permite que um usuário anônimo crie uma conta de Usuário Padrão na plataforma
     */
    @PostMapping("/public/create-with-email-confirmation-token")
    fun createUserAccountWithConfirmationToken(
        @RequestBody dto: CreateUserAccountWithConfirmationTokenDTO
    ) = ok {
        UserAccountViewModel(
            userAccountService.createUserAccountWithConfirmationToken(dto)
        )
    }

    /**
     * Endpoint for specification #F8358859 (anonymous)
     *
     * Permite que o ator envie um e-mail de confirmação de posse de um endereço de e-mail. Tal e-mail permite que o
     * ator possa, por exemplo, criar uma conta de usuário padrão
     */
    @PostMapping("/public/send-email-confirmation-mail")
    fun sendEmailConfirmationMail(
       @RequestBody dto: SendEmailConfirmationMailDTO
    ) = ok {
        userAccountService.sendEmailConfirmationMail(dto)
    }

    /**
     * Endpoint for specification #0EA0C547 (anonymous)
     *
     * Permite o ator a enviar um e-mail de troca de senha
     */
    @PostMapping("/public/send-password-reset-mail")
    fun sendPasswordResetMail(
        @RequestBody dto: SendPasswordResetMailDTO
    ) = ok {
        userAccountService.sendPasswordResetMail(dto)
    }

    /**
     * Endpoint used to consume the token sent by the password reset mail (#0EA0C547) (anonymous)
     */
    @PostMapping("/public/update-password-with-token")
    fun updatePasswordWithToken(
        @RequestBody dto: UpdatePasswordWithTokenDTO
    ) = ok {
        UserAccountViewModel(
            userAccountService.updatePasswordWithToken(dto)
        )
    }

    /**
     * Endpoint for specification #22254D5B (authenticated)
     *
     * Permite que o ator troque a senha de sua conta
     */
    @PutMapping("/me/password")
    fun updatePassword(
        @AuthenticationPrincipal requestClient: RequestClient,
        @RequestBody dto: UpdatePasswordDTO
    ) = ok {
        UserAccountViewModel(
            userAccountService.updatePassword(requestClient.userId().toString(), dto)
        )
    }
}
