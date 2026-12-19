package io.felipepoliveira.specops.api.config

import io.felipepoliveira.specops.api.errors.ApiError
import io.felipepoliveira.specops.api.extensions.addErrorHeader
import io.felipepoliveira.specops.components.maildelivery.LocalDevelopmentMailDelivery
import io.felipepoliveira.specops.errors.BusinessRuleError
import io.felipepoliveira.specops.errors.BusinessRuleException
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.ErrorResponse
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class ExceptionHandler {

    private val logger = LoggerFactory.getLogger(LocalDevelopmentMailDelivery::class.java)

    /**
     * For BusinessRuleException context: Return multiple HTTP status depending on the BusinessRuleError
     */
    @ExceptionHandler(BusinessRuleException::class)
    fun businessRuleException(e: BusinessRuleException): ResponseEntity<Any> {
        return ResponseEntity
            .status(businessRuleErrorToHttpCode(e.error))
            .addErrorHeader(e)
            .body(e.details)
    }

    /**
     * For general purposes errors: 500
     */
    @ExceptionHandler(Exception::class)
    fun exception(e: Exception, req: HttpServletRequest): ResponseEntity<ErrorResponse> {
        logger.error("|UNCAUGHT ERROR| for: ${req.remoteAddr} | error: ${e.message} | responding with: HTTP 500")
        e.printStackTrace()

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .addErrorHeader(ApiError.INTERNAL_SERVER_ERROR)
            .build()
    }


    /**
     * For known HTTP exceptions: 400
     */
    @ExceptionHandler(value = [
        HttpRequestMethodNotSupportedException::class, HttpMessageNotReadableException::class,
        MethodArgumentTypeMismatchException::class, MissingServletRequestParameterException::class,
    ])
    fun knownHttpRelatedErrors(e: Exception, req: HttpServletRequest): ResponseEntity<ErrorResponse> {
        logger.warn("|CAUGHT ERROR| for: ${req.remoteAddr} | error: ${e.message} | responding with: HTTP 400")
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .addErrorHeader(ApiError.BAD_REQUEST)
            .build()
    }

    /**
     * For requests that do not match any API endpoint: 404
     */
    @ExceptionHandler(value = [NoResourceFoundException::class, NoHandlerFoundException::class])
    fun endpointNotFound(e: Exception, req: HttpServletRequest): ResponseEntity<ErrorResponse> {
        logger.warn("|CAUGHT ERROR| for: ${req.remoteAddr} | error: ${e.message} | responding with: HTTP 404")
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .addErrorHeader(ApiError.NOT_FOUND)
            .build()
    }
}

fun businessRuleErrorToHttpCode(error: BusinessRuleError): HttpStatus {
    return when(error) {
        BusinessRuleError.CONFLICT -> HttpStatus.FORBIDDEN
        BusinessRuleError.DATA_FORMAT_ERROR -> HttpStatus.BAD_REQUEST
        BusinessRuleError.DATA_VALIDATION_RULES -> HttpStatus.UNPROCESSABLE_CONTENT
        BusinessRuleError.FORBIDDEN -> HttpStatus.FORBIDDEN
        BusinessRuleError.INVALID_CREDENTIALS -> HttpStatus.UNAUTHORIZED
        BusinessRuleError.NOT_FOUND -> HttpStatus.NOT_FOUND
        BusinessRuleError.UNEXPECTED_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR
    }
}