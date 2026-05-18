package com.shopnex.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized error response body returned by GlobalExceptionHandler.
 * All API errors follow this structure for consistency.
 */
@Data
@AllArgsConstructor
public class ApiError {

    /** HTTP status code (e.g., 400, 404, 500) */
    private int status;

    /** Short error code or title (e.g., "NOT_FOUND") */
    private String error;

    /** Human-readable explanation of what went wrong */
    private String message;

    /** Timestamp when the error occurred */
    private LocalDateTime timestamp;

    /** Optional map of field-level validation errors */
    private Map<String, String> fieldErrors;

    /** Constructor for simple errors without field-level detail */
    public ApiError(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
