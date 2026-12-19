package io.felipepoliveira.specops.config

import io.felipepoliveira.specops.components.Environment
import io.felipepoliveira.specops.components.MailDelivery
import java.util.Properties

interface ContextualBeans : Environment {

    /**
     * Return properties used in JPA context
     */
    fun jpaProperties(): Properties

    /**
     * MailDelivery component implementation
     */
    fun mailDelivery(): MailDelivery
}