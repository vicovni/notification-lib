package com.example.notification.provider.twilio;

import com.example.notification.channel.sms.SmsNotification;
import com.example.notification.channel.sms.SmsProvider;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ConfigurationException;
import com.example.notification.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Twilio SMS provider implementation.
 * This is a simulated implementation for the challenge.
 * In production, this would make actual HTTP calls to Twilio API.
 */
@Slf4j
public class TwilioSmsProvider implements SmsProvider {
    private final TwilioConfig config;

    private TwilioSmsProvider(Builder builder) {
        this.config = builder.config;
        validateConfig();
    }

    private void validateConfig() {
        if (config.getAccountSid() == null || config.getAccountSid().isBlank()) {
            throw new ConfigurationException(
                    "Twilio Account SID is required",
                    "twilio.accountSid",
                    ErrorCode.MISSING_CONFIGURATION
            );
        }

        if (config.getAuthToken() == null || config.getAuthToken().isBlank()) {
            throw new ConfigurationException(
                    "Twilio Auth Token is required",
                    "twilio.authToken",
                    ErrorCode.MISSING_CONFIGURATION
            );
        }

        if (config.getFromNumber() == null || config.getFromNumber().isBlank()) {
            throw new ConfigurationException(
                    "Twilio from number is required",
                    "twilio.fromNumber",
                    ErrorCode.MISSING_CONFIGURATION
            );
        }
    }

    @Override
    public NotificationResult send(SmsNotification sms) {
        log.info("Simulating Twilio SMS send to: {}", sms.getPhoneNumber());
        log.debug("Twilio config - From: {}, AccountSid: {}", config.getFromNumber(),
                config.getAccountSid().substring(0, Math.min(10, config.getAccountSid().length())) + "...");
        log.debug("SMS message: {}", sms.getMessage());

        try {
            // Simulate sending
            // In production, this would be:
            // Twilio.init(config.getAccountSid(), config.getAuthToken());
            // Message message = Message.creator(
            //     new PhoneNumber(sms.getPhoneNumber()),
            //     new PhoneNumber(config.getFromNumber()),
            //     sms.getMessage()
            // ).create();

            String messageId = "SM" + UUID.randomUUID().toString().replace("-", "");

            Map<String, Object> providerResponse = new HashMap<>();
            providerResponse.put("provider", "twilio");
            providerResponse.put("to", sms.getPhoneNumber());
            providerResponse.put("from", config.getFromNumber());
            providerResponse.put("messageId", messageId);
            providerResponse.put("status", "queued");
            providerResponse.put("segments", calculateSegments(sms.getMessage()));

            log.info("Twilio simulation successful - messageId: {}", messageId);

            return NotificationResult.success(
                    sms.getId(),
                    messageId,
                    providerResponse
            );

        } catch (Exception e) {
            log.error("Twilio simulation error", e);
            return NotificationResult.failure(
                    sms.getId(),
                    "Failed to send via Twilio: " + e.getMessage(),
                    ErrorCode.PROVIDER_UNAVAILABLE
            );
        }
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(SmsNotification sms) {
        return CompletableFuture.supplyAsync(() -> send(sms));
    }

    @Override
    public String getProviderName() {
        return "Twilio";
    }

    /**
     * Calculates the number of SMS segments for a message.
     * GSM-7: 160 chars per segment
     * Unicode: 70 chars per segment
     */
    private int calculateSegments(String message) {
        if (message == null) {
            return 0;
        }

        // Simple approximation - in production would check for unicode chars
        int charsPerSegment = 160;
        int length = message.length();

        if (length <= charsPerSegment) {
            return 1;
        }

        // For concatenated messages, header takes 7 chars
        charsPerSegment = 153;
        return (int) Math.ceil((double) length / charsPerSegment);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a Twilio provider from environment variables.
     * Expects: TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, TWILIO_FROM_NUMBER
     *
     * @return a new provider instance
     */
    public static TwilioSmsProvider fromEnv() {
        TwilioConfig config = TwilioConfig.builder()
                .accountSid(System.getenv("TWILIO_ACCOUNT_SID"))
                .authToken(System.getenv("TWILIO_AUTH_TOKEN"))
                .fromNumber(System.getenv("TWILIO_FROM_NUMBER"))
                .build();

        return TwilioSmsProvider.builder()
                .config(config)
                .build();
    }

    /**
     * Builder for TwilioSmsProvider.
     */
    public static class Builder {
        private TwilioConfig config;

        public Builder config(TwilioConfig config) {
            this.config = config;
            return this;
        }

        public Builder accountSid(String accountSid) {
            if (this.config == null) {
                this.config = TwilioConfig.builder().build();
            }
            this.config = TwilioConfig.builder()
                    .accountSid(accountSid)
                    .authToken(this.config.getAuthToken())
                    .fromNumber(this.config.getFromNumber())
                    .build();
            return this;
        }

        public Builder authToken(String authToken) {
            if (this.config == null) {
                this.config = TwilioConfig.builder().build();
            }
            this.config = TwilioConfig.builder()
                    .accountSid(this.config.getAccountSid())
                    .authToken(authToken)
                    .fromNumber(this.config.getFromNumber())
                    .build();
            return this;
        }

        public Builder fromNumber(String fromNumber) {
            if (this.config == null) {
                this.config = TwilioConfig.builder().build();
            }
            this.config = TwilioConfig.builder()
                    .accountSid(this.config.getAccountSid())
                    .authToken(this.config.getAuthToken())
                    .fromNumber(fromNumber)
                    .build();
            return this;
        }

        public TwilioSmsProvider build() {
            if (config == null) {
                throw new IllegalStateException("Twilio configuration is required");
            }
            return new TwilioSmsProvider(this);
        }
    }
}
