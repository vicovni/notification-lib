package com.example.notification.service;

import com.example.notification.channel.NotificationChannelRegistry;
import com.example.notification.channel.email.EmailNotification;
import com.example.notification.core.ChannelType;
import com.example.notification.core.NotificationChannel;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ChannelNotFoundException;
import com.example.notification.validation.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationChannelRegistry mockRegistry;

    @Mock
    private NotificationChannel mockChannel;

    private NotificationService service;

    @BeforeEach
    void setUp() {
        service = NotificationService.builder()
                .registry(mockRegistry)
                .enableAsync(true)
                .build();
    }

    @Test
    void shouldSendEmailSuccessfully() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        when(mockRegistry.getChannel(ChannelType.EMAIL)).thenReturn(mockChannel);
        when(mockChannel.validate(email)).thenReturn(ValidationResult.valid());
        when(mockChannel.send(email)).thenReturn(
                NotificationResult.success(email.getId(), "provider-123")
        );

        NotificationResult result = service.send(email);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(email.getId());
        verify(mockRegistry).getChannel(ChannelType.EMAIL);
        verify(mockChannel).validate(email);
        verify(mockChannel).send(email);
    }

    @Test
    void shouldFailWhenValidationFails() {
        EmailNotification email = EmailNotification.builder()
                .recipient("invalid-email")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        when(mockRegistry.getChannel(ChannelType.EMAIL)).thenReturn(mockChannel);
        when(mockChannel.validate(email)).thenReturn(
                ValidationResult.invalid("email", "Invalid email format")
        );

        NotificationResult result = service.send(email);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).contains("Validation failed");
        verify(mockChannel, never()).send(any());
    }

    @Test
    void shouldFailWhenChannelNotFound() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        when(mockRegistry.getChannel(ChannelType.EMAIL))
                .thenThrow(new ChannelNotFoundException(ChannelType.EMAIL));

        NotificationResult result = service.send(email);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).contains("Channel not found");
    }

    @Test
    void shouldSendAsyncSuccessfully() {
        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        when(mockRegistry.getChannel(ChannelType.EMAIL)).thenReturn(mockChannel);
        when(mockChannel.validate(email)).thenReturn(ValidationResult.valid());
        when(mockChannel.send(email)).thenReturn(
                NotificationResult.success(email.getId(), "provider-123")
        );

        CompletableFuture<NotificationResult> future = service.sendAsync(email);

        // Wait for completion and get result
        NotificationResult result = future.join();

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(email.getId());
    }

    @Test
    void shouldSendBatchSuccessfully() {
        EmailNotification email1 = EmailNotification.builder()
                .recipient("test1@example.com")
                .subject("Test 1")
                .htmlBody("<h1>Test 1</h1>")
                .build();

        EmailNotification email2 = EmailNotification.builder()
                .recipient("test2@example.com")
                .subject("Test 2")
                .htmlBody("<h1>Test 2</h1>")
                .build();

        when(mockRegistry.getChannel(ChannelType.EMAIL)).thenReturn(mockChannel);
        when(mockChannel.validate(any())).thenReturn(ValidationResult.valid());
        when(mockChannel.send(any())).thenAnswer(invocation -> {
            EmailNotification email = invocation.getArgument(0);
            return NotificationResult.success(email.getId(), "provider-123");
        });

        List<NotificationResult> results = service.sendBatch(List.of(email1, email2));

        assertThat(results).hasSize(2);
        assertThat(results).allMatch(NotificationResult::isSuccess);
    }

    @Test
    void shouldThrowExceptionWhenAsyncNotEnabled() {
        NotificationService syncService = NotificationService.builder()
                .registry(mockRegistry)
                .enableAsync(false)
                .build();

        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        assertThatThrownBy(() -> syncService.sendAsync(email))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Async operations are not enabled");
    }

    @Test
    void shouldBuildWithChannels() {
        when(mockChannel.getType()).thenReturn(ChannelType.EMAIL);

        NotificationService builtService = NotificationService.builder()
                .addChannel(mockChannel)
                .build();

        assertThat(builtService).isNotNull();
    }
}
