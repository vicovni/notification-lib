package com.example.notification.validation;

import com.example.notification.exception.ErrorCode;

import java.util.regex.Pattern;

/**
 * Validator for phone numbers.
 * Validates phone numbers in E.164 format: +[country code][number]
 */
public class PhoneValidator {
    // E.164 format: + followed by 1-15 digits
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+[1-9]\\d{1,14}$"
    );

    /**
     * Validates a phone number.
     *
     * @param phoneNumber the phone number to validate
     * @return validation result
     */
    public ValidationResult validate(String phoneNumber) {
        ValidationResult.Builder builder = ValidationResult.builder();

        if (phoneNumber == null || phoneNumber.isBlank()) {
            builder.addError(new ValidationError(
                    "phoneNumber",
                    "Phone number is required",
                    ErrorCode.MISSING_REQUIRED_FIELD
            ));
            return builder.build();
        }

        String trimmedPhone = phoneNumber.trim();

        // Check format
        if (!PHONE_PATTERN.matcher(trimmedPhone).matches()) {
            builder.addError(new ValidationError(
                    "phoneNumber",
                    "Invalid phone number format. Expected E.164 format: +[country code][number] (e.g., +525512345678)",
                    ErrorCode.INVALID_PHONE_FORMAT
            ));
        }

        return builder.build();
    }
}
