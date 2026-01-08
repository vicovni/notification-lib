package com.example.notification.channel.push;

import com.example.notification.core.ChannelType;
import com.example.notification.core.NotificationResult;
import com.example.notification.validation.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PushChannelTest {

    @Mock
    private PushProvider mockProvider;

    private PushChannel channel;

    @BeforeEach
    void setUp() {
        when(mockProvider.getProviderName()).thenReturn("MockProvider");
        channel = PushChannel.builder()
                .provider(mockProvider)
                .build();
    }

    @Test
    void shouldReturnPushChannelType() {
        assertThat(channel.getType()).isEqualTo(ChannelType.PUSH);
    }

    @Test
    void shouldValidatePushSuccessfully() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.ANDROID)
                .title("Test Title")
                .body("Test Body")
                .build();

        ValidationResult result = channel.validate(push);

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void shouldFailValidationWhenDeviceTokenMissing() {
        PushNotification push = PushNotification.builder()
                .platform(Platform.ANDROID)
                .title("Test Title")
                .body("Test Body")
                .build();

        ValidationResult result = channel.validate(push);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("device token")
        );
    }

    @Test
    void shouldFailValidationWhenPlatformMissing() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .title("Test Title")
                .body("Test Body")
                .build();

        ValidationResult result = channel.validate(push);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("platform")
        );
    }

    @Test
    void shouldFailValidationWhenTitleMissing() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.ANDROID)
                .body("Test Body")
                .build();

        ValidationResult result = channel.validate(push);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("title")
        );
    }

    @Test
    void shouldFailValidationWhenBodyMissing() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.ANDROID)
                .title("Test Title")
                .build();

        ValidationResult result = channel.validate(push);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("body")
        );
    }

    @Test
    void shouldFailValidationWhenBadgeNegative() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.IOS)
                .title("Test Title")
                .body("Test Body")
                .badge(-1)
                .build();

        ValidationResult result = channel.validate(push);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("badge")
        );
    }

    @Test
    void shouldSendPushSuccessfully() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.ANDROID)
                .title("Test Title")
                .body("Test Body")
                .build();

        NotificationResult expectedResult = NotificationResult.success(push.getId(), "provider-123");
        when(mockProvider.send(push)).thenReturn(expectedResult);

        NotificationResult result = channel.send(push);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(push.getId());
        verify(mockProvider).send(push);
    }

    @Test
    void shouldSendPushAsynchronously() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.IOS)
                .title("Test Title")
                .body("Test Body")
                .build();

        NotificationResult expectedResult = NotificationResult.success(push.getId(), "provider-123");
        when(mockProvider.sendAsync(push)).thenReturn(CompletableFuture.completedFuture(expectedResult));

        CompletableFuture<NotificationResult> future = channel.sendAsync(push);

        NotificationResult result = future.join();
        assertThat(result.isSuccess()).isTrue();
        verify(mockProvider).sendAsync(push);
    }

    @Test
    void shouldSupportPushNotification() {
        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123")
                .platform(Platform.ANDROID)
                .title("Test Title")
                .body("Test Body")
                .build();

        assertThat(channel.supports(push)).isTrue();
    }
}
