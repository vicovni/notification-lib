package com.example.notification.channel.email;

import com.example.notification.core.ChannelType;
import com.example.notification.core.Notification;
import com.example.notification.core.NotificationChannel;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ErrorCode;
import com.example.notification.validation.EmailValidator;
import com.example.notification.validation.ValidationResult;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;

/**
 * Email channel implementation.
 * Uses an EmailProvider to send emails.
 */
@Slf4j
public class EmailChannel implements NotificationChannel {
    private final EmailProvider provider;
    private final EmailValidator validator;

    private EmailChannel(Builder builder) {
        this.provider = builder.provider;
        this.validator = new EmailValidator();
    }

    @Override
    public ChannelType getType() {
        return ChannelType.EMAIL;
    }

    @Override
    public NotificationResult send(Notification notification) {
        if (!(notification instanceof EmailNotification email)) {
            log.error("Invalid notification type: {}", notification.getClass().getName());
            return NotificationResult.failure(
                    notification.getId(),
                    "Invalid notification type for email channel",
                    ErrorCode.CHANNEL_NOT_SUPPORTED
            );
        }

        log.debug("Sending email via provider: {}", provider.getProviderName());
        return provider.send(email);
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        if (!(notification instanceof EmailNotification email)) {
            return CompletableFuture.completedFuture(
                    NotificationResult.failure(
                            notification.getId(),
                            "Invalid notification type for email channel",
                            ErrorCode.CHANNEL_NOT_SUPPORTED
                    )
            );
        }

        return provider.sendAsync(email);
    }

    @Override
    public ValidationResult validate(Notification notification) {
        if (!(notification instanceof EmailNotification email)) {
            return ValidationResult.invalid("notification", "Invalid notification type for email channel");
        }

        ValidationResult.Builder builder = ValidationResult.builder();

        // Validate recipient email
        ValidationResult recipientValidation = validator.validate(email.getRecipient());
        if (!recipientValidation.isValid()) {
            recipientValidation.getErrors().forEach(builder::addError);
        }

        // Validate subject
        if (email.getSubject() == null || email.getSubject().isBlank()) {
            builder.addError("subject", "Subject is required");
        }

        // Validate body
        if ((email.getHtmlBody() == null || email.getHtmlBody().isBlank()) &&
                (email.getTextBody() == null || email.getTextBody().isBlank())) {
            builder.addError("body", "At least one of htmlBody or textBody is required");
        }

        // Validate CC emails
        if (email.getCc() != null) {
            for (String cc : email.getCc()) {
                ValidationResult ccValidation = validator.validate(cc);
                if (!ccValidation.isValid()) {
                    builder.addError("cc", "Invalid CC email: " + cc);
                }
            }
        }

        // Validate BCC emails
        if (email.getBcc() != null) {
            for (String bcc : email.getBcc()) {
                ValidationResult bccValidation = validator.validate(bcc);
                if (!bccValidation.isValid()) {
                    builder.addError("bcc", "Invalid BCC email: " + bcc);
                }
            }
        }

        // Validate replyTo
        if (email.getReplyTo() != null && !email.getReplyTo().isBlank()) {
            ValidationResult replyToValidation = validator.validate(email.getReplyTo());
            if (!replyToValidation.isValid()) {
                builder.addError("replyTo", "Invalid replyTo email: " + email.getReplyTo());
            }
        }

        return builder.build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for EmailChannel.
     */
    public static class Builder {
        private EmailProvider provider;

        public Builder provider(EmailProvider provider) {
            this.provider = provider;
            return this;
        }

        public EmailChannel build() {
            if (provider == null) {
                throw new IllegalStateException("Email provider is required");
            }
            return new EmailChannel(this);
        }
    }
}
