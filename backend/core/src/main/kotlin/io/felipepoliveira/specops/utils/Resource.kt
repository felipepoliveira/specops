package io.felipepoliveira.specops.utils

import io.felipepoliveira.specops.config.SupportedLanguage
import java.io.InputStream

final class Resource {
    companion object {

        /**
         * Return a localized resource. The given parameter path should contain a value like
         * `"/path/to/res/resource.{{lang}}.txt"` the function will replace the {{lang}} placeholder
         * by the text value of language parameter to lower case and will use it to localize the resource.
         *
         * For parameter: `SupportedLanguage.PT_BR` the lookup will be `pt_br` resulting in
         * `"/path/to/res/resource.pt_br.txt"`
         *
         * @throws IllegalArgumentException If the resource is not found
         */
        fun getLocalizedResource(path: String, language: SupportedLanguage): InputStream {
            val langCode = language.toString().lowercase()
            val normalizedPath = path
                .replace("{{lang}}", langCode)
                .replace("{{language}}", langCode)
            return Companion::class.java.getResourceAsStream(normalizedPath) ?: throw IllegalArgumentException(
                "Resource not found: $normalizedPath"
            )
        }
    }
}