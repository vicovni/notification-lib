package com.example.notification.provider.firebase;

import com.example.notification.channel.push.Platform;
import com.example.notification.channel.push.PushNotification;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FirebasePushProviderTest {

    @Test
    void shouldCreateProviderWithValidConfig() {
        FirebaseConfig config = FirebaseConfig.builder()
                .projectId("test-project-123")
                .credentialsPath("/path/to/credentials.json")
                .build();

        FirebasePushProvider provider = FirebasePushProvider.builder()
                .config(config)
                .build();

        assertThat(provider).isNotNull();
        assertThat(provider.getProviderName()).isEqualTo("Firebase Cloud Messaging");
    }

    @Test
    void shouldFailWithoutProjectId() {
        FirebaseConfig config = FirebaseConfig.builder()
                .credentialsPath("/path/to/credentials.json")
                .build();

        assertThatThrownBy(() ->
                FirebasePushProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("project ID");
    }

    @Test
    void shouldFailWithoutCredentialsPath() {
        FirebaseConfig config = FirebaseConfig.builder()
                .projectId("test-project-123")
                .build();

        assertThatThrownBy(() ->
                FirebasePushProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("credentials");
    }

    @Test
    void shouldSimulateSendSuccessfully() {
        FirebasePushProvider provider = FirebasePushProvider.builder()
                .projectId("test-project-123")
                .credentialsPath("/path/to/credentials.json")
                .build();

        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123456")
                .platform(Platform.ANDROID)
                .title("Test Notification")
                .body("This is a test")
                .build();

        NotificationResult result = provider.send(push);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(push.getId());
        assertThat(result.getProviderId()).startsWith("fcm-");
        assertThat(result.getProviderResponse()).containsKey("provider");
        assertThat(result.getProviderResponse().get("provider")).isEqualTo("firebase");
    }

    @Test
    void shouldSimulateAsyncSendSuccessfully() {
        FirebasePushProvider provider = FirebasePushProvider.builder()
                .projectId("test-project-123")
                .credentialsPath("/path/to/credentials.json")
                .build();

        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123456")
                .platform(Platform.IOS)
                .title("Test Notification")
                .body("This is a test")
                .badge(5)
                .build();

        CompletableFuture<NotificationResult> future = provider.sendAsync(push);

        // Wait for completion and get result
        NotificationResult result = future.join();

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    void shouldSimulateMulticastSendSuccessfully() {
        FirebasePushProvider provider = FirebasePushProvider.builder()
                .projectId("test-project-123")
                .credentialsPath("/path/to/credentials.json")
                .build();

        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123456")
                .platform(Platform.ANDROID)
                .title("Test Notification")
                .body("This is a test")
                .build();

        List<String> tokens = List.of(
                "token1",
                "token2",
                "token3"
        );

        NotificationResult result = provider.sendToMultiple(push, tokens);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProviderId()).startsWith("fcm-multi-");
        assertThat(result.getProviderResponse().get("deviceCount")).isEqualTo(3);
    }

    @Test
    void shouldBuildWithFluentApi() {
        FirebasePushProvider provider = FirebasePushProvider.builder()
                .projectId("test-project")
                .credentialsPath("/path/to/creds.json")
                .build();

        assertThat(provider.getProviderName()).isEqualTo("Firebase Cloud Messaging");
    }
}
