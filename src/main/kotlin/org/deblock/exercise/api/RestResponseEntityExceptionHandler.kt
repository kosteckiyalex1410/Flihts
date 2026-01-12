package org.deblock.exercise.api

import jakarta.validation.ConstraintViolationException
import org.deblock.exercise.api.ErrorResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@ControllerAdvice
class RestResponseEntityExceptionHandler : ResponseEntityExceptionHandler() {

    /**
     * Handles validation errors coming from @RequestBody validation.
     * Example: @Valid DTO fails → MethodArgumentNotValidException
     */
    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any> {
        val error = ErrorResponse(ex.statusCode.value(), ex.message)
        return ResponseEntity.badRequest().body(error)
    }

    /**
     * Handles validation errors coming from @RequestParam, @PathVariable, @Validated controller methods.
     * Example: @Min, @Max, @Future, @Size fail → ConstraintViolationException
     */
    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException): ResponseEntity<ErrorResponse> {
        val message = ex.constraintViolations.joinToString("; ") { violation ->
            "${violation.propertyPath}: ${violation.message}"
        }
        val error = ErrorResponse(HttpStatus.BAD_REQUEST.value(), message)
        return ResponseEntity.badRequest().body(error)
    }
}