package io.felipepoliveira.specops.features.auth

enum class UserAgentType {
    /**
     * The client can not identify the user agent type
     */
    UNKNOWN,

    /**
     * The application of the user agent is a web browser
     */
    WEB_BROWSER,
}