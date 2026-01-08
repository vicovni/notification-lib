package com.example.notification.exception;

import lombok.Getter;

/**
 * Base exception for all notification-related errors.
 */
@Getter
public class NotificationException extends RuntimeException {
    private final String notificationId;
    private final ErrorCode errorCode;

    public NotificationException(String message, String notificationId, ErrorCode errorCode) {
        super(message);
        this.notificationId = notificationId;
        this.errorCode = errorCode;
    }

    public NotificationException(String message, String notificationId, ErrorCode errorCode, Throwable cause) {
        super(message, cause);
        this.notificationId = notificationId;
        this.errorCode = errorCode;
    }

    public NotificationException(String message, ErrorCode errorCode) {
        this(message, null, errorCode);
    }

    public NotificationException(String message, ErrorCode errorCode, Throwable cause) {
        this(message, null, errorCode, cause);
    }
}
