package io.felipepoliveira.specops.components

/**
 * Component responsible for mail delivery in the application
 */
interface MailDelivery {
    /**
     * Send an e-mail following the given configuration
     */
    fun sendMail(sendMail: SendMailConfiguration);
}

class MailContent(
    /**
     * The content of the mail
     */
    val content: ByteArray,
    /**
     * The content type
     */
    val type: MailContentType,
)

enum class MailContentType(
    /**
     * The file extension (without the dot) used when the content is stored as a file
     */
    val extension: String,
) {
    /**
     * The mail will use text/html MIME Type
     */
    TEXT_HTML("html")
}

class SendMailConfiguration(
    /**
     * The main recipient of the mail
     */
    val to: String,
    /**
     * The mail subject
     */
    val subject: String,
    /**
     * The content of the mail
     */
    val content: MailContent,
)