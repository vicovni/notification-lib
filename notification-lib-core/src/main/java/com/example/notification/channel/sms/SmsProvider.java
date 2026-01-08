package com.example.notification.channel.sms;

import com.example.notification.core.NotificationResult;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for SMS providers.
 * Implementations should handle the actual sending of SMS through their respective APIs.
 */
public interface SmsProvider {
    /**
     * Sends an SMS synchronously.
     *
     * @param sms the SMS to send
     * @return the result of the send operation
     */
    NotificationResult send(SmsNotification sms);

    /**
     * Sends an SMS asynchronously.
     *
     * @param sms the SMS to send
     * @return a CompletableFuture with the result
     */
    CompletableFuture<NotificationResult> sendAsync(SmsNotification sms);

    /**
     * Gets the provider name.
     *
     * @return the provider name
     */
    String getProviderName();
}
