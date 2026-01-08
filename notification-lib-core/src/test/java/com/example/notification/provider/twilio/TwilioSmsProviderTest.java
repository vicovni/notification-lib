package com.example.notification.provider.twilio;

import com.example.notification.channel.sms.SmsNotification;
import com.example.notification.core.NotificationResult;
import com.example.notification.exception.ConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TwilioSmsProviderTest {

    @Test
    void shouldCreateProviderWithValidConfig() {
        TwilioConfig config = TwilioConfig.builder()
                .accountSid("ACtest123456789")
                .authToken("test-auth-token")
                .fromNumber("+15005550006")
                .build();

        TwilioSmsProvider provider = TwilioSmsProvider.builder()
                .config(config)
                .build();

        assertThat(provider).isNotNull();
        assertThat(provider.getProviderName()).isEqualTo("Twilio");
    }

    @Test
    void shouldFailWithoutAccountSid() {
        TwilioConfig config = TwilioConfig.builder()
                .authToken("test-auth-token")
                .fromNumber("+15005550006")
                .build();

        assertThatThrownBy(() ->
                TwilioSmsProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("Account SID");
    }

    @Test
    void shouldFailWithoutAuthToken() {
        TwilioConfig config = TwilioConfig.builder()
                .accountSid("ACtest123456789")
                .fromNumber("+15005550006")
                .build();

        assertThatThrownBy(() ->
                TwilioSmsProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("Auth Token");
    }

    @Test
    void shouldFailWithoutFromNumber() {
        TwilioConfig config = TwilioConfig.builder()
                .accountSid("ACtest123456789")
                .authToken("test-auth-token")
                .build();

        assertThatThrownBy(() ->
                TwilioSmsProvider.builder()
                        .config(config)
                        .build()
        ).isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("from number");
    }

    @Test
    void shouldSimulateSendSuccessfully() {
        TwilioSmsProvider provider = TwilioSmsProvider.builder()
                .accountSid("ACtest123456789")
                .authToken("test-auth-token")
                .fromNumber("+15005550006")
                .build();

        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Hello World")
                .build();

        NotificationResult result = provider.send(sms);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNotificationId()).isEqualTo(sms.getId());
        assertThat(result.getProviderId()).startsWith("SM");
        assertThat(result.getProviderResponse()).containsKey("provider");
        assertThat(result.getProviderResponse().get("provider")).isEqualTo("twilio");
    }

    @Test
    void shouldSimulateAsyncSendSuccessfully() {
        TwilioSmsProvider provider = TwilioSmsProvider.builder()
                .accountSid("ACtest123456789")
                .authToken("test-auth-token")
                .fromNumber("+15005550006")
                .build();

        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Hello World")
                .build();

        CompletableFuture<NotificationResult> future = provider.sendAsync(sms);

        // Wait for completion and get result
        NotificationResult result = future.join();

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    void shouldBuildWithFluentApi() {
        TwilioSmsProvider provider = TwilioSmsProvider.builder()
                .accountSid("ACtest123456789")
                .authToken("test-token")
                .fromNumber("+15005550006")
                .build();

        assertThat(provider.getProviderName()).isEqualTo("Twilio");
    }
}
