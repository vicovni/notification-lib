package com.example.notification.channel.email;

import com.example.notification.core.NotificationResult;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for email providers.
 * Implementations should handle the actual sending of emails through their respective APIs.
 */
public interface EmailProvider {
    /**
     * Sends an email synchronously.
     *
     * @param email the email to send
     * @return the result of the send operation
     */
    NotificationResult send(EmailNotification email);

    /**
     * Sends an email asynchronously.
     *
     * @param email the email to send
     * @return a CompletableFuture with the result
     */
    CompletableFuture<NotificationResult> sendAsync(EmailNotification email);

    /**
     * Gets the provider name.
     *
     * @return the provider name
     */
    String getProviderName();
}
