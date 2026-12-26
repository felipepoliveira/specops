package io.felipepoliveira.specops.features.useraccount

import io.felipepoliveira.specops.components.MailContent
import io.felipepoliveira.specops.components.MailContentType
import io.felipepoliveira.specops.components.MailDelivery
import io.felipepoliveira.specops.components.SendMailConfiguration
import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.components.I18n
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.features.useraccount.security.EmailConfirmationTokenProvider
import io.felipepoliveira.specops.features.useraccount.security.PasswordResetTokenProvider
import io.felipepoliveira.specops.utils.Resource
import io.felipepoliveira.specops.utils.WildcardString
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.temporal.ChronoUnit

@Component
class UserAccountMail(
    private val emailConfirmationTokenProvider: EmailConfirmationTokenProvider,
    private val passwordResetTokenProvider: PasswordResetTokenProvider,
    private val contextualBeans: ContextualBeans,
    private val i18n: I18n,
    private val mailDelivery: MailDelivery
) {

    /**
     * Send the email confirmation mail (#F8358859) to the given e-mail. The attached token is the only proof of
     * ownership of the e-mail, as expected by `UserAccountService.createUserAccountWithConfirmationToken`
     */
    fun sendEmailConfirmationByTokenMail(
        userEmail: String,
        lang: SupportedLanguage
    ) {

        // get the mail content
        val mailTemplateContentInputStream = Resource.getLocalizedResource(
            "/mailTemplates/emailConfirmation/{{lang}}.html",
            lang
        )
        val mailTemplateContent = mailTemplateContentInputStream.readAllBytes().toString(StandardCharsets.UTF_8)
        mailTemplateContentInputStream.close()

        // generate the verification link
        val verificationToken = emailConfirmationTokenProvider.generate(
            userEmail,
            Instant.now().plus(15, ChronoUnit.MINUTES)
        ).token
        val verificationUrl = contextualBeans.getWebAppUrl() + "/create-account?token=$verificationToken"

        // process the content of the email
        val mailContentWildcardStr = WildcardString(mailTemplateContent)
        mailContentWildcardStr.values["emailVerificationUrl"] = verificationUrl

        // send the mail
        mailDelivery.sendMail(SendMailConfiguration(
            to = userEmail,
            subject = i18n.getString(lang, I18n.STR_EMAIL_CONFIRMATION_SUBJECT),
            content = MailContent(
                type = MailContentType.TEXT_HTML,
                content = mailContentWildcardStr.toString().toByteArray(StandardCharsets.UTF_8)
            )
        ))
    }

    /**
     * Send the password reset mail (#0EA0C547) to the given user. The attached token identifies the user by its
     * public UUID (`userId` claim), as expected by `UserAccountService.updatePasswordWithToken`
     */
    fun sendPasswordResetByTokenMail(
        user: UserAccountModel,
        lang: SupportedLanguage
    ) {

        // get the mail content
        val mailTemplateContentInputStream = Resource.getLocalizedResource(
            "/mailTemplates/passwordReset/{{lang}}.html",
            lang
        )
        val mailTemplateContent = mailTemplateContentInputStream.readAllBytes().toString(StandardCharsets.UTF_8)
        mailTemplateContentInputStream.close()

        // generate the verification link
        val verificationToken = passwordResetTokenProvider.generate(
            user.uuid.toString(),
            Instant.now().plus(15, ChronoUnit.MINUTES)
        ).token
        val verificationUrl = contextualBeans.getWebAppUrl() + "/password-reset?token=$verificationToken"

        // process the content of the email
        val mailContentWildcardStr = WildcardString(mailTemplateContent)
        mailContentWildcardStr.values["passwordResetUrl"] = verificationUrl

        // send the mail
        mailDelivery.sendMail(SendMailConfiguration(
            to = user.email,
            subject = i18n.getString(lang, I18n.STR_EMAIL_PASSWORD_RESET_SUBJECT),
            content = MailContent(
                type = MailContentType.TEXT_HTML,
                content = mailContentWildcardStr.toString().toByteArray(StandardCharsets.UTF_8)
            )
        ))
    }

}