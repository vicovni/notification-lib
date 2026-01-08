package com.example.notification.service;

import com.example.notification.channel.NotificationChannelRegistry;
import com.example.notification.core.Notification;
import com.example.notification.core.NotificationChannel;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ErrorCode;
import com.example.notification.exception.ProviderException;
import com.example.notification.exception.ValidationException;
import com.example.notification.validation.ValidationResult;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main facade for sending notifications.
 * This is the primary entry point for client code.
 */
@Slf4j
public class NotificationService {
    private final NotificationChannelRegistry registry;
    private final ExecutorService executorService;
    private final boolean asyncEnabled;

    private NotificationService(Builder builder) {
        this.registry = builder.registry;
        this.asyncEnabled = builder.asyncEnabled;
        this.executorService = builder.asyncEnabled
                ? Executors.newFixedThreadPool(builder.threadPoolSize)
                : null;
    }

    /**
     * Sends a notification synchronously.
     *
     * @param notification the notification to send
     * @return the result of the send operation
     */
    public NotificationResult send(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("Notification cannot be null");
        }

        log.info("Sending notification {} via channel {}", notification.getId(), notification.getChannelType());

        try {
            // Get channel
            NotificationChannel channel = registry.getChannel(notification.getChannelType());

            // Validate
            ValidationResult validation = channel.validate(notification);
            if (!validation.isValid()) {
                log.warn("Validation failed for notification {}: {}",
                        notification.getId(), validation.getErrors());
                throw new ValidationException(validation.getErrors());
            }

            // Send
            NotificationResult result = channel.send(notification);

            if (result.isSuccess()) {
                log.info("Successfully sent notification {} via provider {}",
                        notification.getId(), result.getProviderId());
            } else {
                log.error("Failed to send notification {}: {}",
                        notification.getId(), result.getErrorMessage());
            }

            return result;

        } catch (ValidationException e) {
            log.error("Validation error for notification {}: {}",
                    notification.getId(), e.getMessage());
            return NotificationResult.failure(
                    notification.getId(),
                    "Validation failed: " + e.getMessage(),
                    ErrorCode.INVALID_RECIPIENT
            );

        } catch (ProviderException e) {
            log.error("Provider error for notification {}: {}",
                    notification.getId(), e.getMessage());
            return NotificationResult.failure(
                    notification.getId(),
                    e.getMessage(),
                    e.getErrorCode()
            );

        } catch (Exception e) {
            log.error("Unexpected error for notification {}: {}",
                    notification.getId(), e.getMessage(), e);
            return NotificationResult.failure(
                    notification.getId(),
                    "Internal error: " + e.getMessage(),
                    ErrorCode.INTERNAL_ERROR
            );
        }
    }

    /**
     * Sends a notification asynchronously.
     *
     * @param notification the notification to send
     * @return a CompletableFuture with the result
     * @throws IllegalStateException if async is not enabled
     */
    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        if (!asyncEnabled) {
            throw new IllegalStateException("Async operations are not enabled. " +
                    "Enable async in NotificationService.Builder");
        }

        return CompletableFuture.supplyAsync(
                () -> send(notification),
                executorService
        ).exceptionally(throwable -> {
            log.error("Async send failed for notification {}", notification.getId(), throwable);
            return NotificationResult.failure(
                    notification.getId(),
                    throwable.getMessage(),
                    ErrorCode.INTERNAL_ERROR
            );
        });
    }

    /**
     * Sends multiple notifications in batch.
     *
     * @param notifications the list of notifications
     * @return list of results
     */
    public List<NotificationResult> sendBatch(List<Notification> notifications) {
        if (notifications == null || notifications.isEmpty()) {
            return List.of();
        }

        log.info("Sending batch of {} notifications", notifications.size());

        List<NotificationResult> results = new ArrayList<>();
        for (Notification notification : notifications) {
            results.add(send(notification));
        }

        long successCount = results.stream().filter(NotificationResult::isSuccess).count();
        log.info("Batch send completed: {}/{} successful", successCount, notifications.size());

        return results;
    }

    /**
     * Sends multiple notifications asynchronously in batch.
     *
     * @param notifications the list of notifications
     * @return CompletableFuture with list of results
     */
    public CompletableFuture<List<NotificationResult>> sendBatchAsync(List<Notification> notifications) {
        if (!asyncEnabled) {
            throw new IllegalStateException("Async operations are not enabled");
        }

        if (notifications == null || notifications.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }

        List<CompletableFuture<NotificationResult>> futures = notifications.stream()
                .map(this::sendAsync)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    /**
     * Shuts down the notification service.
     * Should be called when the service is no longer needed.
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            log.info("Shutting down NotificationService executor");
            executorService.shutdown();
        }
    }

    /**
     * Creates a new builder for NotificationService.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for NotificationService.
     */
    public static class Builder {
        private NotificationChannelRegistry registry;
        private boolean asyncEnabled = false;
        private int threadPoolSize = 10;

        /**
         * Sets the channel registry.
         *
         * @param registry the channel registry
         * @return this builder
         */
        public Builder registry(NotificationChannelRegistry registry) {
            this.registry = registry;
            return this;
        }

        /**
         * Registers a notification channel.
         *
         * @param channel the channel to register
         * @return this builder
         */
        public Builder addChannel(NotificationChannel channel) {
            if (this.registry == null) {
                this.registry = new NotificationChannelRegistry();
            }
            this.registry.registerChannel(channel);
            return this;
        }

        /**
         * Enables async operations.
         *
         * @param enabled whether to enable async
         * @return this builder
         */
        public Builder enableAsync(boolean enabled) {
            this.asyncEnabled = enabled;
            return this;
        }

        /**
         * Sets the thread pool size for async operations.
         *
         * @param size the thread pool size
         * @return this builder
         */
        public Builder threadPoolSize(int size) {
            if (size < 1) {
                throw new IllegalArgumentException("Thread pool size must be at least 1");
            }
            this.threadPoolSize = size;
            return this;
        }

        /**
         * Builds the NotificationService.
         *
         * @return the built service
         */
        public NotificationService build() {
            if (registry == null) {
                registry = new NotificationChannelRegistry();
            }

            return new NotificationService(this);
        }
    }
}
