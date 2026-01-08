package com.example.notification.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PhoneValidatorTest {

    private PhoneValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PhoneValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "+525512345678",        // Mexico
            "+14155552671",         // USA
            "+442071838750",        // UK
            "+819012345678",        // Japan
            "+5511987654321"        // Brazil
    })
    void shouldAcceptValidPhoneNumbers(String phone) {
        ValidationResult result = validator.validate(phone);
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "5512345678",           // Missing +
            "+0512345678",          // Starts with 0
            "525512345678",         // Missing +
            "+5",                   // Too short
            "+12345678901234567",   // Too long (>15 digits)
            "+52-551-234-5678",     // Contains dashes
            "+52 55 1234 5678",     // Contains spaces
            ""                      // Empty
    })
    void shouldRejectInvalidPhoneNumbers(String phone) {
        ValidationResult result = validator.validate(phone);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).isNotEmpty();
    }

    @Test
    void shouldRejectNullPhoneNumber() {
        ValidationResult result = validator.validate(null);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getFirstErrorMessage()).contains("required");
    }
}
