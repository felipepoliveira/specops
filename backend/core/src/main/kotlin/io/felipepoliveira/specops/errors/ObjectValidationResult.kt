package io.felipepoliveira.specops.errors

import io.felipepoliveira.specops.extensions.toMap
import org.springframework.validation.BindingResult

data class ObjectValidationResult(
    val errors: MutableMap<String, String>
) {

    constructor(bindingResult: BindingResult) : this(bindingResult.toMap().toMutableMap())

    /**
     * Add a new error entry in the object validation
     */
    fun addError(field: String, value: String) {
        errors[field] = value
    }

    /**
     * Return a flag indicating if the result contains validation errors
     */
    fun hasErrors() = errors.isNotEmpty()
}