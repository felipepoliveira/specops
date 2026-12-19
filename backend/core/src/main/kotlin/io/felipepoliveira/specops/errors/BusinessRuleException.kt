package io.felipepoliveira.specops.errors

class BusinessRuleException(
    /**
     * The business rule error associated with the exception
     */
    val error: BusinessRuleError,
    /**
     * The message associated withe reason of the exception
     */
    message: String,
    /**
     * The error details associated with the business rule exception.
     * This is helpful to show error in specific fields when needed
     */
    val details: Map<String, String>? = null,
) : Exception(message) {

    constructor(validationResult: ObjectValidationResult) : this(
        error = BusinessRuleError.DATA_VALIDATION_RULES,
        message = "Data validation error",
        details = validationResult.errors
    )

}

enum class BusinessRuleError {
    /**
     * A requester resource is owned by another process
     */
    CONFLICT,

    /**
     * The received input is considered invalid because it can not be understood by the server
     */
    DATA_FORMAT_ERROR,

    /**
     * The received input is considered invalid based on the validation rules
     */
    DATA_VALIDATION_RULES,

    /**
     * If the requester has not provided credentials that is allowed to execute the operation
     */
    FORBIDDEN,

    /**
     * If the requester provided invalid credentials
     */
    INVALID_CREDENTIALS,

    /**
     * A requester resource was not found by a given identifier
     */
    NOT_FOUND,

    /**
     * An unexpected context was triggered generating a application error
     */
    UNEXPECTED_ERROR,
}