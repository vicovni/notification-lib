package com.example.notification.provider.firebase;

import com.example.notification.channel.push.PushNotification;
import com.example.notification.channel.push.PushProvider;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ConfigurationException;
import com.example.notification.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Firebase Cloud Messaging (FCM) push provider implementation.
 * This is a simulated implementation for the challenge.
 * In production, this would make actual HTTP calls to Firebase API.
 */
@Slf4j
public class FirebasePushProvider implements PushProvider {
    private final FirebaseConfig config;

    private FirebasePushProvider(Builder builder) {
        this.config = builder.config;
        validateConfig();
    }

    private void validateConfig() {
        if (config.getProjectId() == null || config.getProjectId().isBlank()) {
            throw new ConfigurationException(
                    "Firebase project ID is required",
                    "firebase.projectId",
                    ErrorCode.MISSING_CONFIGURATION
            );
        }

        if (config.getCredentialsPath() == null || config.getCredentialsPath().isBlank()) {
            throw new ConfigurationException(
                    "Firebase credentials path is required",
                    "firebase.credentialsPath",
                    ErrorCode.MISSING_CONFIGURATION
            );
        }
    }

    @Override
    public NotificationResult send(PushNotification push) {
        log.info("Simulating Firebase FCM push send to device: {}",
                maskToken(push.getDeviceToken()));
        log.debug("Firebase config - ProjectId: {}", config.getProjectId());
        log.debug("Push notification - Title: {}, Body: {}, Platform: {}",
                push.getTitle(), push.getBody(), push.getPlatform());

        try {
            // Simulate sending
            // In production, this would be:
            // FirebaseApp app = FirebaseApp.initializeApp(options);
            // Message message = Message.builder()
            //     .setToken(push.getDeviceToken())
            //     .setNotification(Notification.builder()
            //         .setTitle(push.getTitle())
            //         .setBody(push.getBody())
            //         .setImage(push.getImageUrl())
            //         .build())
            //     .putAllData(push.getData())
            //     .build();
            // String response = FirebaseMessaging.getInstance().send(message);

            String messageId = "fcm-" + UUID.randomUUID().toString();

            Map<String, Object> providerResponse = new HashMap<>();
            providerResponse.put("provider", "firebase");
            providerResponse.put("projectId", config.getProjectId());
            providerResponse.put("platform", push.getPlatform().toString());
            providerResponse.put("messageId", messageId);
            providerResponse.put("success", 1);
            providerResponse.put("failure", 0);

            log.info("Firebase simulation successful - messageId: {}", messageId);

            return NotificationResult.success(
                    push.getId(),
                    messageId,
                    providerResponse
            );

        } catch (Exception e) {
            log.error("Firebase simulation error", e);
            return NotificationResult.failure(
                    push.getId(),
                    "Failed to send via Firebase FCM: " + e.getMessage(),
                    ErrorCode.PROVIDER_UNAVAILABLE
            );
        }
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(PushNotification push) {
        return CompletableFuture.supplyAsync(() -> send(push));
    }

    @Override
    public NotificationResult sendToMultiple(PushNotification push, List<String> tokens) {
        log.info("Simulating Firebase FCM multicast send to {} devices", tokens.size());

        try {
            // In production, this would use:
            // MulticastMessage message = MulticastMessage.builder()
            //     .addAllTokens(tokens)
            //     .setNotification(...)
            //     .build();
            // BatchResponse response = FirebaseMessaging.getInstance().sendMulticast(message);

            String messageId = "fcm-multi-" + UUID.randomUUID().toString();

            Map<String, Object> providerResponse = new HashMap<>();
            providerResponse.put("provider", "firebase");
            providerResponse.put("projectId", config.getProjectId());
            providerResponse.put("messageId", messageId);
            providerResponse.put("success", tokens.size());
            providerResponse.put("failure", 0);
            providerResponse.put("deviceCount", tokens.size());

            log.info("Firebase multicast simulation successful - messageId: {}", messageId);

            return NotificationResult.success(
                    push.getId(),
                    messageId,
                    providerResponse
            );

        } catch (Exception e) {
            log.error("Firebase multicast simulation error", e);
            return NotificationResult.failure(
                    push.getId(),
                    "Failed to send multicast via Firebase FCM: " + e.getMessage(),
                    ErrorCode.PROVIDER_UNAVAILABLE
            );
        }
    }

    @Override
    public String getProviderName() {
        return "Firebase Cloud Messaging";
    }

    /**
     * Masks a device token for logging (shows first/last 8 chars).
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 16) {
            return "***";
        }
        return token.substring(0, 8) + "..." + token.substring(token.length() - 8);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a Firebase provider from environment variables.
     * Expects: FIREBASE_PROJECT_ID, FIREBASE_CREDENTIALS_PATH
     *
     * @return a new provider instance
     */
    public static FirebasePushProvider fromEnv() {
        FirebaseConfig config = FirebaseConfig.builder()
                .projectId(System.getenv("FIREBASE_PROJECT_ID"))
                .credentialsPath(System.getenv("FIREBASE_CREDENTIALS_PATH"))
                .build();

        return FirebasePushProvider.builder()
                .config(config)
                .build();
    }

    /**
     * Builder for FirebasePushProvider.
     */
    public static class Builder {
        private FirebaseConfig config;

        public Builder config(FirebaseConfig config) {
            this.config = config;
            return this;
        }

        public Builder projectId(String projectId) {
            if (this.config == null) {
                this.config = FirebaseConfig.builder().build();
            }
            this.config = FirebaseConfig.builder()
                    .projectId(projectId)
                    .credentialsPath(this.config.getCredentialsPath())
                    .build();
            return this;
        }

        public Builder credentialsPath(String credentialsPath) {
            if (this.config == null) {
                this.config = FirebaseConfig.builder().build();
            }
            this.config = FirebaseConfig.builder()
                    .projectId(this.config.getProjectId())
                    .credentialsPath(credentialsPath)
                    .build();
            return this;
        }

        public FirebasePushProvider build() {
            if (config == null) {
                throw new IllegalStateException("Firebase configuration is required");
            }
            return new FirebasePushProvider(this);
        }
    }
}
