package io.felipepoliveira.specops.api.components

import java.util.UUID

interface RequestClient {
    /**
     * Return the session UUID associated with the request
     */
    fun sessionId(): UUID
    /**
     * Return the user UUID associated with the request
     */
    fun userId(): UUID
}