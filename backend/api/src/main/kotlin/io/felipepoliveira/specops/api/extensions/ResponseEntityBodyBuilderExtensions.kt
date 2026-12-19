package io.felipepoliveira.specops.api.extensions

import io.felipepoliveira.specops.api.errors.ApiError
import io.felipepoliveira.specops.errors.BusinessRuleException
import org.springframework.http.ResponseEntity

/**
 * Add X-Error-Code and X-Error-Reason headers based on API context errors
 */
fun ResponseEntity.BodyBuilder.addErrorHeader(error: ApiError, reason: String? = null): ResponseEntity.BodyBuilder {
    return this
        .header("X-Error-Code", error.toString())
        .header("X-Error-Reason", reason ?: error.reason)
}

/**
 * Add X-Error-Code and X-Error-Reason headers based on business rule context
 */
fun ResponseEntity.BodyBuilder.addErrorHeader(e: BusinessRuleException): ResponseEntity.BodyBuilder {
    return this
        .header("X-Error-Code", e.error.toString())
        .header("X-Error-Reason", e.message ?: "Your request brake a validation rule")
}