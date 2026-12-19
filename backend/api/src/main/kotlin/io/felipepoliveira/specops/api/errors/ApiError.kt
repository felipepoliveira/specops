package io.felipepoliveira.specops.api.errors

enum class ApiError(val reason: String) {
    BAD_REQUEST("The client sent a malformed request to the server"),
    INTERNAL_SERVER_ERROR("Internal server error"),
    NOT_FOUND("The requested resource was not found"),
}