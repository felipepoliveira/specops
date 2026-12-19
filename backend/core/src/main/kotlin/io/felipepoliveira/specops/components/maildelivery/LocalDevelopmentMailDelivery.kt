package io.felipepoliveira.specops.components.maildelivery

import io.felipepoliveira.specops.components.MailDelivery
import io.felipepoliveira.specops.components.SendMailConfiguration
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.text.Normalizer

/**
 * MailDelivery used in local development. Instead of sending the mail it exports its content
 * into a file located at `{java.io.tmpdir}/specops/mails`
 */
class LocalDevelopmentMailDelivery(
    private val outputDirectory: Path = Path.of(System.getProperty("java.io.tmpdir"), "specops", "mails"),
) : MailDelivery {

    companion object {
        /**
         * Max length of each user provided segment (subject and recipient) in the file name. Keeps
         * the whole file name below the 255 characters limit of most file systems
         */
        private const val MAX_SEGMENT_LENGTH = 100

        private val DIACRITICS_REGEX = Regex("\\p{M}+")
        private val INVALID_CHARS_REGEX = Regex("[^A-Za-z0-9.@-]+")

        /**
         * Sanitize the given value so it only contains characters valid in file names of any
         * file system. Accents are removed and any sequence of invalid characters becomes `_`
         */
        fun sanitize(value: String): String {
            val sanitized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replace(DIACRITICS_REGEX, "")
                .replace(INVALID_CHARS_REGEX, "_")
                .take(MAX_SEGMENT_LENGTH)
                // avoid names starting/ending with dots (hidden files on Unix, invalid on Windows)
                .trim('_', '.')

            return sanitized.ifEmpty { "_" }
        }
    }

    private val logger = LoggerFactory.getLogger(LocalDevelopmentMailDelivery::class.java)

    override fun sendMail(sendMail: SendMailConfiguration) {
        Files.createDirectories(outputDirectory)

        val fileName = listOf(
            sanitize(sendMail.subject),
            sanitize(sendMail.to),
            System.currentTimeMillis().toString(),
        ).joinToString("_") + ".${sendMail.content.type.extension}"

        val file = Files.write(outputDirectory.resolve(fileName), sendMail.content.content)
        logger.info("Mail to '{}' exported to: {}", sendMail.to, file.toAbsolutePath())
    }
}
