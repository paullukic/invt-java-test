package com.invt.reservation.csv.api.exception;

import java.time.format.DateTimeParseException;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler for all controllers.
 * Provides consistent error responses and proper logging with request context.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation errors (e.g., from date > to date).
     * Returns 400 Bad Request with structured error response.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException e, 
            HttpServletRequest request) {
        log.warn("Validation failed for URI: {} - {}", request.getRequestURI(), e.getMessage());
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("VALIDATION_ERROR", "Invalid request parameters"));
    }

    /**
     * Handles CSV generation failures.
     * Returns 500 Internal Server Error with sanitized message.
     * Logs full stack trace for debugging.
     */
    @ExceptionHandler(CsvGenerationException.class)
    public ResponseEntity<ErrorResponse> handleCsvGenerationException(
            CsvGenerationException e, 
            HttpServletRequest request) {
        log.error("CSV generation failed for URI: {} with params: {} - Error: {}", 
            request.getRequestURI(), 
            request.getQueryString(), 
            e.getMessage(), 
            e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse(
                "CSV_GENERATION_ERROR", 
                "Failed to generate CSV. Please try again or contact support."));
    }

    /**
     * Handles invalid UUID format in path parameters.
     * Returns 400 Bad Request with clear error message.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException e, 
            HttpServletRequest request) {
        String paramName = e.getName();
        Object value = e.getValue();
        String paramValue = value != null ? value.toString() : "null";
        log.warn("Invalid parameter '{}' with value '{}' for URI: {}", 
            paramName, paramValue, request.getRequestURI());
        
        String message = paramName.toLowerCase().contains("id") 
            ? "Invalid UUID format for parameter: " + paramName
            : "Invalid parameter format: " + paramName;
            
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("INVALID_PARAMETER", message));
    }

    /**
     * Handles invalid date format in query parameters.
     * Returns 400 Bad Request with ISO-8601 format hint.
     */
    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<ErrorResponse> handleDateParsing(
            DateTimeParseException e, 
            HttpServletRequest request) {
        log.warn("Invalid date format for URI: {} - Failed to parse: '{}'", 
            request.getRequestURI(), e.getParsedString());
        return ResponseEntity.badRequest()
            .body(new ErrorResponse(
                "INVALID_DATE_FORMAT", 
                "Date must be in ISO-8601 format (e.g., 2022-10-24T00:00:00Z)"));
    }

    /**
     * Handles validation errors for request parameters.
     * Returns 400 Bad Request with details of violations.
     * For example setting null to @NotNull
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException e, 
            HttpServletRequest request) {
        String violations = e.getConstraintViolations().stream()
            .map(v -> v.getPropertyPath() + ": " + v.getMessage())
            .collect(Collectors.joining(", "));
        log.warn("Constraint violation for URI: {} - {}", request.getRequestURI(), violations);
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("VALIDATION_ERROR", "Invalid data: " + violations));
    }

    /**
     * Handles database constraint violations (e.g., duplicate entries).
     * Currently reservation id is not unique key but its generally good to have.
     * Will also prevent log of raw SQL errors to clients.
     * Returns 409 Conflict with appropriate message.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException e, 
            HttpServletRequest request) {
        String message = "Database constraint violation";
        if (e.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
            message = "Duplicate or invalid data";
        }
        log.error("Data integrity violation for URI: {} - {}", request.getRequestURI(), e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.CONFLICT) // 409 Conflict
            .body(new ErrorResponse("DATA_CONFLICT", message));
    }

    /**
     * Fallback handler for all uncaught exceptions.
     * Returns 500 Internal Server Error.
     * Logs full context for debugging production issues.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
            Exception e, 
            HttpServletRequest request) {
        log.error("Unhandled exception for URI: {} with params: {} - Error: {}", 
            request.getRequestURI(), 
            request.getQueryString(), 
            e.getMessage(), 
            e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse(
                "INTERNAL_ERROR", 
                "An unexpected server error occurred. Please contact support."));
    }

}