package io.felipepoliveira.specops.components

import io.felipepoliveira.specops.config.Context

interface Environment {

    /**
     * Return the context where the application is running
     */
    fun getContext(): Context

    /**
     * Return the JDBC Password
     */
    fun getJdbcPassword(): String

    /**
     * Return the JDBC URL
     */
    fun getJdbcUrl(): String

    /**
     * Return the JDBC username
     */
    fun getJdbcUsername(): String

    /**
     * Return the private key used to sign tokens
     */
    fun getTokenSignaturePrivateKey(): String

    /**
     * Return the URL for the webapp
     */
    fun getWebAppUrl(): String
}