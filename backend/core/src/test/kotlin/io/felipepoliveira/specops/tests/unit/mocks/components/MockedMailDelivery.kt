package io.felipepoliveira.specops.tests.unit.mocks.components

import io.felipepoliveira.specops.components.MailDelivery
import io.felipepoliveira.specops.components.SendMailConfiguration
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets

@Component
class MockedMailDelivery : MailDelivery {

    /**
     * Store all mails sent in the mocked context
     */
    val sentMails: MutableList<SendMailConfiguration> = mutableListOf()

    /**
     * Clear all mails sent in the mocked context
     */
    fun clearContext() {
        sentMails.clear()
    }

    override fun sendMail(sendMail: SendMailConfiguration) {
        sentMails.add(sendMail)
        println("---START:Mocked mail delivery---")
        println("---END:Mocked mail delivery---")
    }
}
