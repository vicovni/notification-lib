package com.example.notification.exception;

import com.example.notification.validation.ValidationError;
import lombok.Getter;

import java.util.List;

/**
 * Exception thrown when notification validation fails.
 */
@Getter
public class ValidationException extends NotificationException {
    private final List<ValidationError> errors;

    public ValidationException(String message, String notificationId, List<ValidationError> errors) {
        super(message, notificationId, ErrorCode.INVALID_RECIPIENT);
        this.errors = errors;
    }

    public ValidationException(List<ValidationError> errors) {
        this("Validation failed: " + errors.size() + " error(s)", null, errors);
    }

    public ValidationException(String field, String message) {
        this("Validation failed", null, List.of(new ValidationError(field, message, ErrorCode.INVALID_RECIPIENT)));
    }
}
