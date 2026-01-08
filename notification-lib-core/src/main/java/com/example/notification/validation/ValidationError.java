package com.example.notification.validation;

import com.example.notification.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents a single validation error.
 */
@Getter
@AllArgsConstructor
public class ValidationError {
    /**
     * The field that failed validation
     */
    private final String field;

    /**
     * The error message
     */
    private final String message;

    /**
     * The error code
     */
    private final ErrorCode code;

    public ValidationError(String field, String message) {
        this(field, message, ErrorCode.INVALID_RECIPIENT);
    }
}
