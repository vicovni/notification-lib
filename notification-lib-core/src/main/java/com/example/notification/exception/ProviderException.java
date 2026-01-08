package com.example.notification.exception;

import lombok.Getter;

/**
 * Exception thrown when a provider encounters an error.
 */
@Getter
public class ProviderException extends NotificationException {
    private final int statusCode;
    private final String providerResponse;

    public ProviderException(String message, String notificationId, ErrorCode errorCode, int statusCode, String providerResponse) {
        super(message, notificationId, errorCode);
        this.statusCode = statusCode;
        this.providerResponse = providerResponse;
    }

    public ProviderException(String message, String notificationId, ErrorCode errorCode) {
        this(message, notificationId, errorCode, 0, null);
    }

    public ProviderException(String message, ErrorCode errorCode, Throwable cause) {
        super(message, errorCode, cause);
        this.statusCode = 0;
        this.providerResponse = null;
    }
}
