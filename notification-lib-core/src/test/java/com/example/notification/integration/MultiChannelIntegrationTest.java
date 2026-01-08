package com.example.notification.integration;

import com.example.notification.channel.email.EmailChannel;
import com.example.notification.channel.email.EmailNotification;
import com.example.notification.channel.push.Platform;
import com.example.notification.channel.push.PushChannel;
import com.example.notification.channel.push.PushNotification;
import com.example.notification.channel.sms.SmsChannel;
import com.example.notification.channel.sms.SmsNotification;
import com.example.notification.core.Notification;
import com.example.notification.core.NotificationResult;
import com.example.notification.provider.firebase.FirebasePushProvider;
import com.example.notification.provider.sendgrid.SendGridEmailProvider;
import com.example.notification.provider.twilio.TwilioSmsProvider;
import com.example.notification.service.NotificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test that validates all three channels working together.
 */
class MultiChannelIntegrationTest {

    private NotificationService service;

    @BeforeEach
    void setUp() {
        // Configure all three channels
        SendGridEmailProvider emailProvider = SendGridEmailProvider.builder()
                .apiKey("test-sendgrid-key")
                .fromEmail("test@example.com")
                .fromName("Test App")
                .build();

        TwilioSmsProvider smsProvider = TwilioSmsProvider.builder()
                .accountSid("ACtest123")
                .authToken("test-token")
                .fromNumber("+15005550006")
                .build();

        FirebasePushProvider pushProvider = FirebasePushProvider.builder()
                .projectId("test-project")
                .credentialsPath("/path/to/creds.json")
                .build();

        service = NotificationService.builder()
                .addChannel(EmailChannel.builder()
                        .provider(emailProvider)
                        .build())
                .addChannel(SmsChannel.builder()
                        .provider(smsProvider)
                        .build())
                .addChannel(PushChannel.builder()
                        .provider(pushProvider)
                        .build())
                .enableAsync(true)
                .threadPoolSize(5)
                .build();
    }

    @AfterEach
    void tearDown() {
        if (service != null) {
            service.shutdown();
        }
    }

    @Test
    void shouldSendEmailThroughFullStack() {
        EmailNotification email = EmailNotification.builder()
                .recipient("integration@example.com")
                .subject("Integration Test")
                .htmlBody("<h1>Test</h1>")
                .build();

        NotificationResult result = service.send(email);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProviderId()).startsWith("sg-");
    }

    @Test
    void shouldSendSmsThroughFullStack() {
        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Integration test SMS")
                .build();

        NotificationResult result = service.send(sms);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProviderId()).startsWith("SM");
    }

    @Test
    void shouldSendPushThroughFullStack() {
        PushNotification push = PushNotification.builder()
                .deviceToken("integration-test-token")
                .platform(Platform.ANDROID)
                .title("Integration Test")
                .body("Test push notification")
                .build();

        NotificationResult result = service.send(push);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProviderId()).startsWith("fcm-");
    }

    @Test
    void shouldSendMultipleChannelsInBatch() {
        List<Notification> notifications = List.of(
                EmailNotification.builder()
                        .recipient("user1@example.com")
                        .subject("Batch Email")
                        .htmlBody("<p>Email 1</p>")
                        .build(),

                SmsNotification.builder()
                        .phoneNumber("+525512345678")
                        .message("Batch SMS")
                        .build(),

                PushNotification.builder()
                        .deviceToken("batch-device-token")
                        .platform(Platform.IOS)
                        .title("Batch Push")
                        .body("Batch notification")
                        .build()
        );

        List<NotificationResult> results = service.sendBatch(notifications);

        assertThat(results).hasSize(3);
        assertThat(results).allMatch(NotificationResult::isSuccess);
    }

    @Test
    void shouldSendAsyncAcrossAllChannels() {
        EmailNotification email = EmailNotification.builder()
                .recipient("async@example.com")
                .subject("Async Test")
                .htmlBody("<p>Async</p>")
                .build();

        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Async SMS")
                .build();

        PushNotification push = PushNotification.builder()
                .deviceToken("async-token")
                .platform(Platform.ANDROID)
                .title("Async Push")
                .body("Async notification")
                .build();

        CompletableFuture<NotificationResult> emailFuture = service.sendAsync(email);
        CompletableFuture<NotificationResult> smsFuture = service.sendAsync(sms);
        CompletableFuture<NotificationResult> pushFuture = service.sendAsync(push);

        CompletableFuture.allOf(emailFuture, smsFuture, pushFuture).join();

        assertThat(emailFuture.join().isSuccess()).isTrue();
        assertThat(smsFuture.join().isSuccess()).isTrue();
        assertThat(pushFuture.join().isSuccess()).isTrue();
    }

    @Test
    void shouldHandleValidationErrorsAcrossChannels() {
        // Invalid email
        EmailNotification invalidEmail = EmailNotification.builder()
                .recipient("invalid-email")
                .subject("Test")
                .htmlBody("<p>Test</p>")
                .build();

        NotificationResult emailResult = service.send(invalidEmail);
        assertThat(emailResult.isSuccess()).isFalse();

        // Invalid phone
        SmsNotification invalidSms = SmsNotification.builder()
                .phoneNumber("invalid-phone")
                .message("Test")
                .build();

        NotificationResult smsResult = service.send(invalidSms);
        assertThat(smsResult.isSuccess()).isFalse();

        // Missing title
        PushNotification invalidPush = PushNotification.builder()
                .deviceToken("test-token")
                .platform(Platform.ANDROID)
                .body("Only body")
                .build();

        NotificationResult pushResult = service.send(invalidPush);
        assertThat(pushResult.isSuccess()).isFalse();
    }
}
