package io.felipepoliveira.specops.tests

import io.felipepoliveira.specops.components.MailDelivery
import io.felipepoliveira.specops.config.Context
import io.felipepoliveira.specops.config.ContextualBeans
import io.felipepoliveira.specops.tests.unit.mocks.components.MockedMailDelivery
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.ComponentScans
import org.springframework.context.annotation.Configuration
import org.springframework.validation.SmartValidator
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import java.util.Properties

@Configuration
@ComponentScans(value = [
    ComponentScan("io.felipepoliveira.specops.components"),
    ComponentScan("io.felipepoliveira.specops.features"),
    ComponentScan("io.felipepoliveira.specops.tests.unit.mocks"),
])
class UnitTestsConfiguration : ContextualBeans {

    @Autowired
    private lateinit var mockedMailDelivery: MockedMailDelivery

    override fun getContext() = Context.TEST

    // Unit tests do not connect to a database (DAOs are mocked in memory), so JDBC/JPA values are never used
    override fun getJdbcPassword() = ""

    override fun getJdbcUrl() = ""

    override fun getJdbcUsername() = ""

    override fun jpaProperties() = Properties()

    override fun mailDelivery(): MailDelivery = mockedMailDelivery

    override fun getTokenSignaturePrivateKey() = "SecretKeyUsedInTestEnvironment"

    override fun getWebAppUrl() = "http://localhost"

    @Bean
    fun smartValidator(): SmartValidator = LocalValidatorFactoryBean()
}
