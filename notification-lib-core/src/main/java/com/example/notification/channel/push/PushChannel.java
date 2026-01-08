package com.example.notification.channel.push;

import com.example.notification.core.ChannelType;
import com.example.notification.core.Notification;
import com.example.notification.core.NotificationChannel;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ErrorCode;
import com.example.notification.validation.ValidationResult;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;

/**
 * Push notification channel implementation.
 * Uses a PushProvider to send push notifications.
 */
@Slf4j
public class PushChannel implements NotificationChannel {
    private final PushProvider provider;

    private PushChannel(Builder builder) {
        this.provider = builder.provider;
    }

    @Override
    public ChannelType getType() {
        return ChannelType.PUSH;
    }

    @Override
    public NotificationResult send(Notification notification) {
        if (!(notification instanceof PushNotification push)) {
            log.error("Invalid notification type: {}", notification.getClass().getName());
            return NotificationResult.failure(
                    notification.getId(),
                    "Invalid notification type for push channel",
                    ErrorCode.CHANNEL_NOT_SUPPORTED
            );
        }

        log.debug("Sending push notification via provider: {}", provider.getProviderName());
        return provider.send(push);
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        if (!(notification instanceof PushNotification push)) {
            return CompletableFuture.completedFuture(
                    NotificationResult.failure(
                            notification.getId(),
                            "Invalid notification type for push channel",
                            ErrorCode.CHANNEL_NOT_SUPPORTED
                    )
            );
        }

        return provider.sendAsync(push);
    }

    @Override
    public ValidationResult validate(Notification notification) {
        if (!(notification instanceof PushNotification push)) {
            return ValidationResult.invalid("notification", "Invalid notification type for push channel");
        }

        ValidationResult.Builder builder = ValidationResult.builder();

        // Validate device token
        if (push.getDeviceToken() == null || push.getDeviceToken().isBlank()) {
            builder.addError("deviceToken", "Device token is required");
        }

        // Validate platform
        if (push.getPlatform() == null) {
            builder.addError("platform", "Platform is required");
        }

        // Validate title
        if (push.getTitle() == null || push.getTitle().isBlank()) {
            builder.addError("title", "Title is required");
        }

        // Validate body
        if (push.getBody() == null || push.getBody().isBlank()) {
            builder.addError("body", "Body is required");
        }

        // Validate badge (if present)
        if (push.getBadge() != null && push.getBadge() < 0) {
            builder.addError("badge", "Badge must be a non-negative number");
        }

        return builder.build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for PushChannel.
     */
    public static class Builder {
        private PushProvider provider;

        public Builder provider(PushProvider provider) {
            this.provider = provider;
            return this;
        }

        public PushChannel build() {
            if (provider == null) {
                throw new IllegalStateException("Push provider is required");
            }
            return new PushChannel(this);
        }
    }
}
