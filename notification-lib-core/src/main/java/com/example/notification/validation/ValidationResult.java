package com.example.notification.validation;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result type for validation operations.
 * Encapsulates validation success/failure without throwing exceptions.
 */
@Getter
public class ValidationResult {
    private final boolean valid;
    private final List<ValidationError> errors;

    private ValidationResult(boolean valid, List<ValidationError> errors) {
        this.valid = valid;
        this.errors = Collections.unmodifiableList(errors);
    }

    /**
     * Creates a valid result.
     *
     * @return a valid result
     */
    public static ValidationResult valid() {
        return new ValidationResult(true, Collections.emptyList());
    }

    /**
     * Creates an invalid result with errors.
     *
     * @param errors the validation errors
     * @return an invalid result
     */
    public static ValidationResult invalid(List<ValidationError> errors) {
        return new ValidationResult(false, errors);
    }

    /**
     * Creates an invalid result with a single error.
     *
     * @param field   the field that failed validation
     * @param message the error message
     * @return an invalid result
     */
    public static ValidationResult invalid(String field, String message) {
        return invalid(List.of(new ValidationError(field, message)));
    }

    /**
     * Gets the first error message, if any.
     *
     * @return the first error message, or null if valid
     */
    public String getFirstErrorMessage() {
        return errors.isEmpty() ? null : errors.get(0).getMessage();
    }

    /**
     * Builder for accumulating validation errors.
     */
    public static class Builder {
        private final List<ValidationError> errors = new ArrayList<>();

        /**
         * Adds a validation error.
         *
         * @param field   the field that failed
         * @param message the error message
         * @return this builder
         */
        public Builder addError(String field, String message) {
            errors.add(new ValidationError(field, message));
            return this;
        }

        /**
         * Adds a validation error.
         *
         * @param error the validation error
         * @return this builder
         */
        public Builder addError(ValidationError error) {
            errors.add(error);
            return this;
        }

        /**
         * Builds the validation result.
         *
         * @return valid if no errors, invalid otherwise
         */
        public ValidationResult build() {
            return errors.isEmpty() ? valid() : invalid(errors);
        }

        /**
         * Checks if there are any errors.
         *
         * @return true if there are errors
         */
        public boolean hasErrors() {
            return !errors.isEmpty();
        }
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }
}
