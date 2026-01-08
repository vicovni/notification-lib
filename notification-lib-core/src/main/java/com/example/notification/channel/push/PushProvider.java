package com.example.notification.channel.push;

import com.example.notification.core.NotificationResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Interface for push notification providers.
 * Implementations should handle the actual sending of push notifications through their respective APIs.
 */
public interface PushProvider {
    /**
     * Sends a push notification synchronously.
     *
     * @param push the push notification to send
     * @return the result of the send operation
     */
    NotificationResult send(PushNotification push);

    /**
     * Sends a push notification asynchronously.
     *
     * @param push the push notification to send
     * @return a CompletableFuture with the result
     */
    CompletableFuture<NotificationResult> sendAsync(PushNotification push);

    /**
     * Sends a push notification to multiple device tokens.
     *
     * @param push   the push notification to send
     * @param tokens list of device tokens
     * @return the result of the send operation
     */
    NotificationResult sendToMultiple(PushNotification push, List<String> tokens);

    /**
     * Gets the provider name.
     *
     * @return the provider name
     */
    String getProviderName();
}
