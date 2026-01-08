package com.example.notification.provider.sendgrid;

import com.example.notification.channel.email.EmailNotification;
import com.example.notification.channel.email.EmailProvider;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ConfigurationException;
import com.example.notification.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * SendGrid email provider implementation.
 * This is a simulated implementation for the challenge.
 * In production, this would make actual HTTP calls to SendGrid API.
 */
@Slf4j
public class SendGridEmailProvider implements EmailProvider {
    private final SendGridConfig config;

    private SendGridEmailProvider(Builder builder) {
        this.config = builder.config;
        validateConfig();
    }

    private void validateConfig() {
        if (config.getApiKey() == null || config.getApiKey().isBlank()) {
            throw new ConfigurationException(
                    "SendGrid API key is required",
                    "sendgrid.apiKey",
                    ErrorCode.MISSING_API_KEY
            );
        }

        if (config.getFromEmail() == null || config.getFromEmail().isBlank()) {
            throw new ConfigurationException(
                    "SendGrid from email is required",
                    "sendgrid.fromEmail",
                    ErrorCode.MISSING_CONFIGURATION
            );
        }
    }

    @Override
    public NotificationResult send(EmailNotification email) {
        log.info("Simulating SendGrid email send to: {}", email.getRecipient());
        log.debug("SendGrid config - From: {}, FromName: {}", config.getFromEmail(), config.getFromName());
        log.debug("Email subject: {}", email.getSubject());

        try {
            // Simulate sending
            // In production, this would be:
            // SendGrid sg = new SendGrid(config.getApiKey());
            // Request request = new Request();
            // request.setMethod(Method.POST);
            // request.setEndpoint("mail/send");
            // request.setBody(buildRequestBody(email));
            // Response response = sg.api(request);

            String messageId = "sg-" + UUID.randomUUID().toString();

            Map<String, Object> providerResponse = new HashMap<>();
            providerResponse.put("provider", "sendgrid");
            providerResponse.put("to", email.getRecipient());
            providerResponse.put("from", config.getFromEmail());
            providerResponse.put("subject", email.getSubject());
            providerResponse.put("messageId", messageId);
            providerResponse.put("status", "queued");

            log.info("SendGrid simulation successful - messageId: {}", messageId);

            return NotificationResult.success(
                    email.getId(),
                    messageId,
                    providerResponse
            );

        } catch (Exception e) {
            log.error("SendGrid simulation error", e);
            return NotificationResult.failure(
                    email.getId(),
                    "Failed to send via SendGrid: " + e.getMessage(),
                    ErrorCode.PROVIDER_UNAVAILABLE
            );
        }
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(EmailNotification email) {
        return CompletableFuture.supplyAsync(() -> send(email));
    }

    @Override
    public String getProviderName() {
        return "SendGrid";
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a SendGrid provider from environment variables.
     * Expects: SENDGRID_API_KEY, SENDGRID_FROM_EMAIL, SENDGRID_FROM_NAME
     *
     * @return a new provider instance
     */
    public static SendGridEmailProvider fromEnv() {
        SendGridConfig config = SendGridConfig.builder()
                .apiKey(System.getenv("SENDGRID_API_KEY"))
                .fromEmail(System.getenv("SENDGRID_FROM_EMAIL"))
                .fromName(System.getenv("SENDGRID_FROM_NAME"))
                .build();

        return SendGridEmailProvider.builder()
                .config(config)
                .build();
    }

    /**
     * Builder for SendGridEmailProvider.
     */
    public static class Builder {
        private SendGridConfig config;

        public Builder config(SendGridConfig config) {
            this.config = config;
            return this;
        }

        public Builder apiKey(String apiKey) {
            if (this.config == null) {
                this.config = SendGridConfig.builder().build();
            }
            this.config = SendGridConfig.builder()
                    .apiKey(apiKey)
                    .fromEmail(this.config.getFromEmail())
                    .fromName(this.config.getFromName())
                    .build();
            return this;
        }

        public Builder fromEmail(String fromEmail) {
            if (this.config == null) {
                this.config = SendGridConfig.builder().build();
            }
            this.config = SendGridConfig.builder()
                    .apiKey(this.config.getApiKey())
                    .fromEmail(fromEmail)
                    .fromName(this.config.getFromName())
                    .build();
            return this;
        }

        public Builder fromName(String fromName) {
            if (this.config == null) {
                this.config = SendGridConfig.builder().build();
            }
            this.config = SendGridConfig.builder()
                    .apiKey(this.config.getApiKey())
                    .fromEmail(this.config.getFromEmail())
                    .fromName(fromName)
                    .build();
            return this;
        }

        public SendGridEmailProvider build() {
            if (config == null) {
                throw new IllegalStateException("SendGrid configuration is required");
            }
            return new SendGridEmailProvider(this);
        }
    }
}
