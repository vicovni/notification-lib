package com.example.notification.validation;

import com.example.notification.exception.ErrorCode;

import java.util.regex.Pattern;

/**
 * Validator for email addresses.
 */
public class EmailValidator {
    // RFC 5322 simplified pattern for email validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$"
    );

    private static final int MAX_EMAIL_LENGTH = 254;

    /**
     * Validates an email address.
     *
     * @param email the email to validate
     * @return validation result
     */
    public ValidationResult validate(String email) {
        ValidationResult.Builder builder = ValidationResult.builder();

        if (email == null || email.isBlank()) {
            builder.addError(new ValidationError(
                    "email",
                    "Email is required",
                    ErrorCode.MISSING_REQUIRED_FIELD
            ));
            return builder.build();
        }

        String trimmedEmail = email.trim();

        // Check length
        if (trimmedEmail.length() > MAX_EMAIL_LENGTH) {
            builder.addError(new ValidationError(
                    "email",
                    "Email is too long (max " + MAX_EMAIL_LENGTH + " characters)",
                    ErrorCode.INVALID_EMAIL_FORMAT
            ));
        }

        // Check format
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            builder.addError(new ValidationError(
                    "email",
                    "Invalid email format: " + trimmedEmail,
                    ErrorCode.INVALID_EMAIL_FORMAT
            ));
        }

        return builder.build();
    }
}
