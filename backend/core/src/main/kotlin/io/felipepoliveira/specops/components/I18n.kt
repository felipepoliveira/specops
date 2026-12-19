package io.felipepoliveira.specops.components

import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.utils.Resource
import org.springframework.stereotype.Component
import java.util.Properties
import kotlin.collections.iterator

@Component
final class I18n {

    /**
     * Store all the localized strings from app
     */
    private var localizedStrings: MutableMap<SupportedLanguage, Map<String, String>> = mutableMapOf()

    companion object {
        const val STR_EMAIL_CONFIRMATION_SUBJECT = "mails.emailConfirmation.subject"
        const val STR_EMAIL_PASSWORD_RESET_SUBJECT = "mails.passwordReset.subject"
        const val STR_ORGANIZATION_MEMBER_INVITE_SUBJECT = "mails.organizationMemberInvite.subject"

        /**
         * Store all string properties contained in i18n files so it can be loaded
         * during the object initialization
         */
        private val ALL_PROPS = arrayOf(
            STR_EMAIL_CONFIRMATION_SUBJECT,
            STR_EMAIL_PASSWORD_RESET_SUBJECT,
            STR_ORGANIZATION_MEMBER_INVITE_SUBJECT,
        )
    }

    init {
        // load all entries from supported languages
        for (lang in SupportedLanguage.entries) {

            // create the i18n strings for the given lang and associated with the object prop
            var localizedStringEntries = mutableMapOf<String, String>()
            localizedStrings[lang] = localizedStringEntries

            // read the properties file
            val i18nPropFile = Properties()
            i18nPropFile.load(Resource.getLocalizedResource(
                "/i18n/strings/{{language}}.properties", lang)
            )

            // pass all values from prop file into the in-memory map
            for ((key, value) in i18nPropFile) {
                localizedStringEntries[key.toString()] = value.toString()
            }
        }
    }

    /**
     * Return an i18n string entry based on the given language and key
     * @param lang - A entry from SupportedLanguage enum
     * @param key - Should be a valid string entry contained in I18n.ALL_PROPS field
     * @throws RuntimeException - If lang is not found on the entries map. This should not happen as the initialization
     * populate all supported languages
     * @throws IllegalArgumentException - If given a key that was not loaded during the initialization
     */
    fun getString(lang: SupportedLanguage, key: String): String {
        val langStrings = localizedStrings[lang] ?: throw RuntimeException("Could not find language \"$lang\" from i18n")
        return langStrings[key] ?: throw IllegalArgumentException("Could not find key \"$key\" from i18n")
    }
}