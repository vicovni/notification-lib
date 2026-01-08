package com.example.notification.exception;

import lombok.Getter;

import java.time.Instant;

/**
 * Exception thrown when rate limit is exceeded.
 */
@Getter
public class RateLimitException extends NotificationException {
    private final Instant retryAfter;

    public RateLimitException(String message, String notificationId, Instant retryAfter) {
        super(message, notificationId, ErrorCode.PROVIDER_RATE_LIMIT);
        this.retryAfter = retryAfter;
    }

    public RateLimitException(Instant retryAfter) {
        this("Rate limit exceeded", null, retryAfter);
    }
}
