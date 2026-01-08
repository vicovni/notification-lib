package com.example.notification.exception;

import lombok.Getter;

/**
 * Exception thrown when configuration is missing or invalid.
 */
@Getter
public class ConfigurationException extends NotificationException {
    private final String configKey;

    public ConfigurationException(String message, String configKey, ErrorCode errorCode) {
        super(message, errorCode);
        this.configKey = configKey;
    }

    public ConfigurationException(String message, ErrorCode errorCode) {
        this(message, null, errorCode);
    }
}
