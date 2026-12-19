package io.felipepoliveira.specops.extensions

import org.springframework.validation.BindingResult

fun BindingResult.toMap(): Map<String, String> {
    return this.fieldErrors.associate { it.field to (it.defaultMessage ?: "") }
}