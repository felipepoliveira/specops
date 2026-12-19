package io.felipepoliveira.specops.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.components.MailDelivery
import jakarta.persistence.EntityManagerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.ComponentScans
import org.springframework.context.annotation.Configuration
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.annotation.EnableTransactionManagement
import org.springframework.validation.SmartValidator
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import javax.sql.DataSource

@ComponentScans(value = [
    ComponentScan("io.felipepoliveira.specops.components"),
    ComponentScan("io.felipepoliveira.specops.dao"),
    ComponentScan("io.felipepoliveira.specops.features"),
])
@Configuration
@EnableTransactionManagement
class CoreConfiguration {

    @Bean
    fun contextualBeans(env: Environment): ContextualBeans {
        return when (env.getContext()) {
            Context.DEVELOPMENT -> DevelopmentContextualBeans(env)
            Context.TEST -> throw RuntimeException("TEST context is not supported when invoking CoreConfiguration")
        }
    }

    @Bean
    fun dataSource(
        contextualBeans: ContextualBeans
    ): DataSource {

        val config = HikariConfig()

        config.jdbcUrl = contextualBeans.getJdbcUrl()
        config.username = contextualBeans.getJdbcUsername()
        config.password = contextualBeans.getJdbcPassword()

        config.driverClassName = com.mysql.cj.jdbc.Driver::class.java.name

        config.maximumPoolSize = 10
        config.minimumIdle = 5
        config.connectionTimeout = 30_000
        config.idleTimeout = 600_000
        config.maxLifetime = 1_800_000

        return HikariDataSource(config)
    }


    /**
     * Return the entity manager factory instance for the JPA implementation of the DAO interface
     */
    @Bean(name = ["entityManagerFactory"])
    fun jpaEntityManager(contextualBeans: ContextualBeans, dataSource: DataSource): LocalContainerEntityManagerFactoryBean {
        val entityManagerFactory = LocalContainerEntityManagerFactoryBean()
        entityManagerFactory.dataSource = dataSource

        // Set the Hibernate dialect to MySQL. This is necessary for Hibernate to generate the correct SQL queries for MySQL.
        val jpaProperties = contextualBeans.jpaProperties()
        entityManagerFactory.setJpaProperties(jpaProperties)

        entityManagerFactory.setPackagesToScan("io.felipepoliveira.specops.features")

        val vendorAdapter = HibernateJpaVendorAdapter()
        entityManagerFactory.jpaVendorAdapter = vendorAdapter

        return entityManagerFactory
    }

    @Bean
    fun mailDelivery(contextualBeans: ContextualBeans): MailDelivery = contextualBeans.mailDelivery()

    /**
     * Implementation for SmartValidator
     */
    @Bean
    fun smartValidator(): SmartValidator = LocalValidatorFactoryBean()

    /**
     * Default instance for transaction management for Spring TX framework
     */
    @Bean
    fun transactionManager(entityManagerFactory: EntityManagerFactory): PlatformTransactionManager {
        val transactionManager = JpaTransactionManager()
        transactionManager.entityManagerFactory = entityManagerFactory
        return transactionManager
    }
}