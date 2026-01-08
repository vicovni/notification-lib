package com.example.notification.provider.sendgrid;

import com.example.notification.channel.email.EmailNotification;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SendGridEmailProviderTest {

    @Test
    void shouldCreateProviderWithValidConfig() {
        SendGridConfig config = SendGridConfig.builder()
                .apiKey("test-api-key")
                .fromEmail("noreply@example.com")
                .fromName("Example App")
                .build();

        SendGridEmailProvider provider = SendGridEmailProvider.builder()
                .config(config)
                .build();

        assertThat(provider).isNotNull();
        assertThat(provider.getProviderName()).isEqualTo("SendGrid");
    }

    @Test
    void shouldFailWithoutApiKey() {
        SendGridConfig config = SendGridConfig.builder()
                .fromEmail("noreply@example.com")
                .build();

        assertThatThrownBy(() ->
                SendGridEmailProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("API key");
    }

    @Test
    void shouldFailWithoutFromEmail() {
        SendGridConfig config = SendGridConfig.builder()
                .apiKey("test-api-key")
                .build();

        assertThatThrownBy(() ->
                SendGridEmailProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("from email");
    }

    @Test
    void shouldSimulateSendSuccessfully() {
        SendGridEmailProvider provider = SendGridEmailProvider.builder()
                .apiKey("test-api-key")
                .fromEmail("noreply@example.com")
                .fromName("Test App")
                .build();

        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test Email")
                .htmlBody("<h1>Hello World</h1>")
                .build();

        NotificationResult result = provider.send(email);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(email.getId());
        assertThat(result.getProviderId()).startsWith("sg-");
        assertThat(result.getProviderResponse()).containsKey("provider");
        assertThat(result.getProviderResponse().get("provider")).isEqualTo("sendgrid");
    }

    @Test
    void shouldSimulateAsyncSendSuccessfully() {
        SendGridEmailProvider provider = SendGridEmailProvider.builder()
                .apiKey("test-api-key")
                .fromEmail("noreply@example.com")
                .build();

        EmailNotification email = EmailNotification.builder()
                .recipient("test@example.com")
                .subject("Test Email")
                .textBody("Hello World")
                .build();

        CompletableFuture<NotificationResult> future = provider.sendAsync(email);

        assertThat(future).isCompleted();
        NotificationResult result = future.join();
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    void shouldBuildWithFluentApi() {
        SendGridEmailProvider provider = SendGridEmailProvider.builder()
                .apiKey("test-key")
                .fromEmail("test@example.com")
                .fromName("Test")
                .build();

        assertThat(provider.getProviderName()).isEqualTo("SendGrid");
    }
}
