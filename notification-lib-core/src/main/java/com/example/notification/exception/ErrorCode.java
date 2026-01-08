package com.example.notification.exception;

import lombok.Getter;

/**
 * Enumeration of error codes for notification operations.
 */
@Getter
public enum ErrorCode {
    // Validation errors (1xxx)
    INVALID_RECIPIENT(1001, "Invalid recipient"),
    INVALID_EMAIL_FORMAT(1002, "Invalid email format"),
    INVALID_PHONE_FORMAT(1003, "Invalid phone number format"),
    MISSING_REQUIRED_FIELD(1004, "Missing required field"),
    INVALID_CONTENT(1005, "Invalid content"),

    // Provider errors (2xxx)
    PROVIDER_UNAVAILABLE(2001, "Provider is unavailable"),
    PROVIDER_AUTH_FAILED(2002, "Provider authentication failed"),
    PROVIDER_RATE_LIMIT(2003, "Provider rate limit exceeded"),
    PROVIDER_INVALID_REQUEST(2004, "Invalid request to provider"),
    PROVIDER_TIMEOUT(2005, "Provider request timeout"),

    // Configuration errors (3xxx)
    MISSING_CONFIGURATION(3001, "Missing configuration"),
    INVALID_CONFIGURATION(3002, "Invalid configuration"),
    MISSING_API_KEY(3003, "Missing API key"),

    // Channel errors (4xxx)
    CHANNEL_NOT_FOUND(4001, "Channel not found"),
    CHANNEL_NOT_SUPPORTED(4002, "Channel not supported"),
    CHANNEL_DISABLED(4003, "Channel is disabled"),

    // Internal errors (5xxx)
    INTERNAL_ERROR(5001, "Internal error"),
    TIMEOUT(5002, "Request timeout"),
    RETRY_EXHAUSTED(5003, "Retry attempts exhausted");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
