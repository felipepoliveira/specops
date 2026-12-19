package io.felipepoliveira.specops.config

import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.components.MailDelivery
import io.felipepoliveira.specops.components.maildelivery.LocalDevelopmentMailDelivery
import java.util.Properties

class DevelopmentContextualBeans(
    private val environment: Environment,
) : ContextualBeans {

    override fun jpaProperties(): Properties {
        val properties = Properties()
        properties.setProperty("hibernate.hbm2ddl.auto", "update");
        properties.setProperty("hibernate.show_sql", "true");

        return properties
    }

    override fun mailDelivery(): MailDelivery = LocalDevelopmentMailDelivery()

    override fun getContext() = Context.DEVELOPMENT

    override fun getJdbcPassword() = environment.getJdbcPassword()

    override fun getJdbcUrl() = environment.getJdbcUrl()

    override fun getJdbcUsername() = environment.getJdbcUsername()

    override fun getTokenSignaturePrivateKey() = environment.getTokenSignaturePrivateKey()

    override fun getWebAppUrl() = environment.getWebAppUrl()
}