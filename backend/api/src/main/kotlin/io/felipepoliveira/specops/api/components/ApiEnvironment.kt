package io.felipepoliveira.specops.api.components

import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.config.Context
import org.springframework.stereotype.Component

/**
 * Environment implementation backed by the application properties (application.properties).
 * All properties are read on startup so missing values fail fast
 */
@Component
class ApiEnvironment(
    springEnvironment: org.springframework.core.env.Environment,
) : Environment {

    private val context =
        springEnvironment.getRequiredProperty("context", Context::class.java)

    private val jdbcPassword =
        springEnvironment.getRequiredProperty("jdbc.password")

    private val jdbcUrl =
        springEnvironment.getRequiredProperty("jdbc.url")

    private val jdbcUsername =
        springEnvironment.getRequiredProperty("jdbc.username")

    private val tokenSignaturePrivateKey =
        springEnvironment.getRequiredProperty("token-signature-private-key")

    private val webAppUrl =
        springEnvironment.getRequiredProperty("web-app-url")

    override fun getContext() = context

    override fun getJdbcPassword() = jdbcPassword

    override fun getJdbcUrl() = jdbcUrl

    override fun getJdbcUsername() = jdbcUsername

    override fun getTokenSignaturePrivateKey() = tokenSignaturePrivateKey

    override fun getWebAppUrl() = webAppUrl
}
