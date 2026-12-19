package io.felipepoliveira.specops.components

import io.felipepoliveira.specops.errors.ObjectValidationResult
import org.springframework.validation.BindingResult
import org.springframework.validation.MapBindingResult
import org.springframework.validation.SmartValidator

abstract class BaseService(
    val validator: SmartValidator
) {

    fun validate(obj: Any): ObjectValidationResult {
        val bindingResult = MapBindingResult(mutableMapOf<String, String>(), "object");
        validator.validate(obj, bindingResult)
        return ObjectValidationResult(bindingResult)
    }
}