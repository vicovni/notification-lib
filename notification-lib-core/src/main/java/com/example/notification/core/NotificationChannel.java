package com.example.notification.core;

import com.example.notification.validation.ValidationResult;

import java.util.concurrent.CompletableFuture;

/**
 * Strategy interface for notification channels.
 * Each channel implementation (Email, SMS, Push, etc.) must implement this interface.
 */
public interface NotificationChannel {
    /**
     * Gets the channel type that this implementation handles.
     *
     * @return the channel type
     */
    ChannelType getType();

    /**
     * Sends a notification synchronously.
     *
     * @param notification the notification to send
     * @return the result of the send operation
     */
    NotificationResult send(Notification notification);

    /**
     * Sends a notification asynchronously.
     *
     * @param notification the notification to send
     * @return a CompletableFuture with the result
     */
    CompletableFuture<NotificationResult> sendAsync(Notification notification);

    /**
     * Validates a notification before sending.
     *
     * @param notification the notification to validate
     * @return the validation result
     */
    ValidationResult validate(Notification notification);

    /**
     * Checks if this channel supports the given notification.
     *
     * @param notification the notification to check
     * @return true if supported, false otherwise
     */
    default boolean supports(Notification notification) {
        return notification.getChannelType() == getType();
    }
}
