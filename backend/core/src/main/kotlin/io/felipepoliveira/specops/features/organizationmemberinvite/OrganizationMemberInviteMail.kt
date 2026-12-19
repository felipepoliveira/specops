package io.felipepoliveira.specops.features.organizationmemberinvite

import io.felipepoliveira.specops.components.I18n
import io.felipepoliveira.specops.components.MailContent
import io.felipepoliveira.specops.components.MailContentType
import io.felipepoliveira.specops.components.MailDelivery
import io.felipepoliveira.specops.components.SendMailConfiguration
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.extensions.escapeHtml
import io.felipepoliveira.specops.features.organizationmemberinvite.security.OrganizationMemberInviteTokenProvider
import io.felipepoliveira.specops.utils.Resource
import io.felipepoliveira.specops.utils.WildcardString
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets

@Component
class OrganizationMemberInviteMail(
    private val contextualBeans: ContextualBeans,
    private val i18n: I18n,
    private val mailDelivery: MailDelivery,
    private val organizationMemberInviteTokenProvider: OrganizationMemberInviteTokenProvider
) {

    /**
     * Send the organization member invite mail (#C1AD27E6 RN03) to the invite e-mail. The mail contains a link,
     * identified by the invite public UUID, used to join the organization (#B8BA4312)
     */
    fun sendInviteMail(
        invite: OrganizationMemberInviteModel,
        organizationName: String,
        lang: SupportedLanguage,
    ) {

        // get the mail content
        val mailTemplateContentInputStream = Resource.getLocalizedResource(
            "/mailTemplates/organizationMemberInvite/{{lang}}.html",
            lang
        )
        val mailTemplateContent = mailTemplateContentInputStream.readAllBytes().toString(StandardCharsets.UTF_8)
        mailTemplateContentInputStream.close()

        // generate the authentication token
        val token = organizationMemberInviteTokenProvider.generate(invite).token

        // generate the link used to join the organization
        val inviteUrl = contextualBeans.getWebAppUrl() + "/organization-invite?id=${invite.uuid}&token=${token}"

        // process the content of the email. User provided values are escaped as they are placed into HTML
        val mailContentWildcardStr = WildcardString(mailTemplateContent)
        mailContentWildcardStr.values["inviteUrl"] = inviteUrl
        mailContentWildcardStr.values["organizationName"] = organizationName.escapeHtml()
        mailContentWildcardStr.values["sentByName"] = invite.sentBy.name.escapeHtml()

        // send the mail
        mailDelivery.sendMail(SendMailConfiguration(
            to = invite.email,
            subject = i18n.getString(lang, I18n.STR_ORGANIZATION_MEMBER_INVITE_SUBJECT),
            content = MailContent(
                type = MailContentType.TEXT_HTML,
                content = mailContentWildcardStr.toString().toByteArray(StandardCharsets.UTF_8)
            )
        ))
    }

}
