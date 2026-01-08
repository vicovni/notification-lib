package com.example.notification.channel.email;

import com.example.notification.core.ChannelType;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ErrorCode;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmailChannelTest {

    @Mock
    private EmailProvider mockProvider;

    private EmailChannel channel;

    @BeforeEach
    void setUp() {
        when(mockProvider.getProviderName()).thenReturn("MockProvider");
        channel = EmailChannel.builder()
                .provider(mockProvider)
                .build();
    }

    @Test
    void shouldReturnEmailChannelType() {
        assertThat(channel.getType()).isEqualTo(ChannelType.EMAIL);
    }

    @Test
    void shouldValidateEmailSuccessfully() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test Subject")
                .htmlBody("<h1>Test</h1>")
                .build();

        ValidationResult result = channel.validate(email);

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void shouldFailValidationWhenSubjectMissing() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .htmlBody("<h1>Test</h1>")
                .build();

        ValidationResult result = channel.validate(email);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).hasSize(1);
        assertThat(result.getFirstErrorMessage()).contains("Subject");
    }

    @Test
    void shouldFailValidationWhenBodyMissing() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .build();

        ValidationResult result = channel.validate(email);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anySatisfy(error ->
                assertThat(error.getMessage()).containsIgnoringCase("body")
        );
    }

    @Test
    void shouldFailValidationWhenRecipientInvalid() {
        EmailNotification email = EmailNotification.builder()
                .recipient("invalid-email")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        ValidationResult result = channel.validate(email);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getFirstErrorMessage()).contains("email");
    }

    @Test
    void shouldSendEmailSuccessfully() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        NotificationResult expectedResult = NotificationResult.success(email.getId(), "provider-123");
        when(mockProvider.send(email)).thenReturn(expectedResult);

        NotificationResult result = channel.send(email);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(email.getId());
        verify(mockProvider).send(email);
    }

    @Test
    void shouldSendEmailAsynchronously() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        NotificationResult expectedResult = NotificationResult.success(email.getId(), "provider-123");
        when(mockProvider.sendAsync(email)).thenReturn(CompletableFuture.completedFuture(expectedResult));

        CompletableFuture<NotificationResult> future = channel.sendAsync(email);

        assertThat(future).isCompleted();
        NotificationResult result = future.join();
        assertThat(result.isSuccess()).isTrue();
        verify(mockProvider).sendAsync(email);
    }

    @Test
    void shouldSupportEmailNotification() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        assertThat(channel.supports(email)).isTrue();
    }
}
