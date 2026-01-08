package com.example.notification.channel.sms;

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
class SmsChannelTest {

    @Mock
    private SmsProvider mockProvider;

    private SmsChannel channel;

    @BeforeEach
    void setUp() {
        when(mockProvider.getProviderName()).thenReturn("MockProvider");
        channel = SmsChannel.builder()
                .provider(mockProvider)
                .build();
    }

    @Test
    void shouldReturnSmsChannelType() {
        assertThat(channel.getType()).isEqualTo(ChannelType.SMS);
    }

    @Test
    void shouldValidateSmsSuccessfully() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Test message")
                .build();

        ValidationResult result = channel.validate(sms);

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void shouldFailValidationWhenPhoneNumberInvalid() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("invalid-phone")
                .message("Test message")
                .build();

        ValidationResult result = channel.validate(sms);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getFirstErrorMessage()).containsIgnoringCase("phone");
    }

    @Test
    void shouldFailValidationWhenMessageMissing() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .build();

        ValidationResult result = channel.validate(sms);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("message")
        );
    }

    @Test
    void shouldFailValidationWhenMessageTooLong() {
        String longMessage = "a".repeat(1601);
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message(longMessage)
                .build();

        ValidationResult result = channel.validate(sms);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getFirstErrorMessage()).contains("too long");
    }

    @Test
    void shouldSendSmsSuccessfully() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Test message")
                .build();

        NotificationResult expectedResult = NotificationResult.success(sms.getId(), "provider-123");
        when(mockProvider.send(sms)).thenReturn(expectedResult);

        NotificationResult result = channel.send(sms);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(sms.getId());
        verify(mockProvider).send(sms);
    }

    @Test
    void shouldSendSmsAsynchronously() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Test message")
                .build();

        NotificationResult expectedResult = NotificationResult.success(sms.getId(), "provider-123");
        when(mockProvider.sendAsync(sms)).thenReturn(CompletableFuture.completedFuture(expectedResult));

        CompletableFuture<NotificationResult> future = channel.sendAsync(sms);

        NotificationResult result = future.join();
        assertThat(result.isSuccess()).isTrue();
        verify(mockProvider).sendAsync(sms);
    }

    @Test
    void shouldSupportSmsNotification() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Test message")
                .build();

        assertThat(channel.supports(sms)).isTrue();
    }
}
