package com.example.notification.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class EmailValidatorTest {

    private EmailValidator validator;

    @BeforeEach
    void setUp() {
        validator = new EmailValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "test@example.com",
            "user+tag@example.co.uk",
            "user.name@example.com",
            "user_name@example-domain.com",
            "user123@test.org"
    })
    void shouldAcceptValidEmails(String email) {
        ValidationResult result = validator.validate(email);
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "invalid",
            "@example.com",
            "test@",
            "test @example.com",
            "test@example",
            "test..user@example.com",
            ""
    })
    void shouldRejectInvalidEmails(String email) {
        ValidationResult result = validator.validate(email);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).isNotEmpty();
    }

    @Test
    void shouldRejectNullEmail() {
        ValidationResult result = validator.validate(null);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getFirstErrorMessage()).contains("required");
    }

    @Test
    void shouldRejectTooLongEmail() {
        String longEmail = "a".repeat(250) + "@example.com";
        ValidationResult result = validator.validate(longEmail);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getFirstErrorMessage()).contains("too long");
    }
}
