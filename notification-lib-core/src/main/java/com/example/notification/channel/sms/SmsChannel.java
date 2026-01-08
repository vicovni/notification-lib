package com.example.notification.channel.sms;

import com.example.notification.core.ChannelType;
import com.example.notification.core.Notification;
import com.example.notification.core.NotificationChannel;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ErrorCode;
import com.example.notification.validation.PhoneValidator;
import com.example.notification.validation.ValidationResult;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;

/**
 * SMS channel implementation.
 * Uses an SmsProvider to send SMS messages.
 */
@Slf4j
public class SmsChannel implements NotificationChannel {
    private final SmsProvider provider;
    private final PhoneValidator validator;

    private SmsChannel(Builder builder) {
        this.provider = builder.provider;
        this.validator = new PhoneValidator();
    }

    @Override
    public ChannelType getType() {
        return ChannelType.SMS;
    }

    @Override
    public NotificationResult send(Notification notification) {
        if (!(notification instanceof SmsNotification sms)) {
            log.error("Invalid notification type: {}", notification.getClass().getName());
            return NotificationResult.failure(
                    notification.getId(),
                    "Invalid notification type for SMS channel",
                    ErrorCode.CHANNEL_NOT_SUPPORTED
            );
        }

        log.debug("Sending SMS via provider: {}", provider.getProviderName());
        return provider.send(sms);
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        if (!(notification instanceof SmsNotification sms)) {
            return CompletableFuture.completedFuture(
                    NotificationResult.failure(
                            notification.getId(),
                            "Invalid notification type for SMS channel",
                            ErrorCode.CHANNEL_NOT_SUPPORTED
                    )
            );
        }

        return provider.sendAsync(sms);
    }

    @Override
    public ValidationResult validate(Notification notification) {
        if (!(notification instanceof SmsNotification sms)) {
            return ValidationResult.invalid("notification", "Invalid notification type for SMS channel");
        }

        ValidationResult.Builder builder = ValidationResult.builder();

        // Validate phone number
        ValidationResult phoneValidation = validator.validate(sms.getPhoneNumber());
        if (!phoneValidation.isValid()) {
            phoneValidation.getErrors().forEach(builder::addError);
        }

        // Validate message
        if (sms.getMessage() == null || sms.getMessage().isBlank()) {
            builder.addError("message", "Message is required");
        } else if (sms.getMessage().length() > 1600) {
            builder.addError("message", "Message is too long (max 1600 characters)");
        }

        return builder.build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for SmsChannel.
     */
    public static class Builder {
        private SmsProvider provider;

        public Builder provider(SmsProvider provider) {
            this.provider = provider;
            return this;
        }

        public SmsChannel build() {
            if (provider == null) {
                throw new IllegalStateException("SMS provider is required");
            }
            return new SmsChannel(this);
        }
    }
}
