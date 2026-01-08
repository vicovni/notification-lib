package com.example.notification.examples;

import com.example.notification.channel.email.EmailChannel;
import com.example.notification.channel.email.EmailNotification;
import com.example.notification.channel.push.Platform;
import com.example.notification.channel.push.PushChannel;
import com.example.notification.channel.push.PushNotification;
import com.example.notification.channel.sms.SmsChannel;
import com.example.notification.channel.sms.SmsNotification;
import com.example.notification.core.NotificationResult;
import com.example.notification.provider.firebase.FirebasePushProvider;
import com.example.notification.provider.sendgrid.SendGridEmailProvider;
import com.example.notification.provider.twilio.TwilioSmsProvider;
import com.example.notification.service.NotificationService;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Quick Start example demonstrating basic usage of the Notification Library.
 *
 * This example shows how to:
 * 1. Configure all three channels (Email, SMS, Push)
 * 2. Send notifications synchronously
 * 3. Send notifications asynchronously
 * 4. Handle results
 */
public class QuickStartExample {

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("  Notification Library - Quick Start Example");
        System.out.println("=".repeat(60));
        System.out.println();

        // 1. Create and configure the NotificationService
        NotificationService service = createNotificationService();

        // 2. Send Email
        sendEmailExample(service);

        // 3. Send SMS
        sendSmsExample(service);

        // 4. Send Push Notification
        sendPushExample(service);

        // 5. Send Async Example
        sendAsyncExample(service);

        // 6. Shutdown service
        service.shutdown();

        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("  Example completed successfully!");
        System.out.println("=".repeat(60));
    }

    /**
     * Creates and configures the NotificationService with all three channels.
     */
    private static NotificationService createNotificationService() {
        System.out.println("📋 Configuring NotificationService...");

        // Configure Email Channel (SendGrid)
        SendGridEmailProvider emailProvider = SendGridEmailProvider.builder()
                .apiKey("test-sendgrid-api-key")
                .fromEmail("noreply@example.com")
                .fromName("Example App")
                .build();

        EmailChannel emailChannel = EmailChannel.builder()
                .provider(emailProvider)
                .build();

        // Configure SMS Channel (Twilio)
        TwilioSmsProvider smsProvider = TwilioSmsProvider.builder()
                .accountSid("ACtest123456789")
                .authToken("test-auth-token")
                .fromNumber("+15005550006")
                .build();

        SmsChannel smsChannel = SmsChannel.builder()
                .provider(smsProvider)
                .build();

        // Configure Push Channel (Firebase)
        FirebasePushProvider pushProvider = FirebasePushProvider.builder()
                .projectId("test-firebase-project")
                .credentialsPath("/path/to/credentials.json")
                .build();

        PushChannel pushChannel = PushChannel.builder()
                .provider(pushProvider)
                .build();

        // Build the service
        NotificationService service = NotificationService.builder()
                .addChannel(emailChannel)
                .addChannel(smsChannel)
                .addChannel(pushChannel)
                .enableAsync(true)
                .threadPoolSize(10)
                .build();

        System.out.println("✅ NotificationService configured with 3 channels");
        System.out.println();

        return service;
    }

    /**
     * Demonstrates sending an email notification.
     */
    private static void sendEmailExample(NotificationService service) {
        System.out.println("📧 Sending Email Notification...");

        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .subject("Welcome to Notification Library!")
                .htmlBody("<h1>Hello!</h1><p>Welcome to our notification library example.</p>")
                .textBody("Hello! Welcome to our notification library example.")
                .build();

        NotificationResult result = service.send(email);

        printResult("Email", result);
        System.out.println();
    }

    /**
     * Demonstrates sending an SMS notification.
     */
    private static void sendSmsExample(NotificationService service) {
        System.out.println("📱 Sending SMS Notification...");

        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("Hello! This is a test SMS from the Notification Library.")
                .build();

        NotificationResult result = service.send(sms);

        printResult("SMS", result);
        System.out.println();
    }

    /**
     * Demonstrates sending a push notification.
     */
    private static void sendPushExample(NotificationService service) {
        System.out.println("🔔 Sending Push Notification...");

        PushNotification push = PushNotification.builder()
                .deviceToken("test-device-token-123456789abcdef")
                .platform(Platform.ANDROID)
                .title("New Message")
                .body("You have a new message from the Notification Library!")
                .badge(5)
                .sound("default")
                .data(Map.of(
                        "messageId", "msg-12345",
                        "senderId", "user-67890"
                ))
                .build();

        NotificationResult result = service.send(push);

        printResult("Push", result);
        System.out.println();
    }

    /**
     * Demonstrates sending notifications asynchronously.
     */
    private static void sendAsyncExample(NotificationService service) {
        System.out.println("⚡ Sending Async Notifications...");

        // Create multiple notifications
        EmailNotification email = EmailNotification.builder()
                .recipient("async@example.com")
                .subject("Async Email")
                .htmlBody("<p>This email was sent asynchronously</p>")
                .build();

        SmsNotification sms = SmsNotification.builder()
                .phoneNumber("+525512345678")
                .message("This SMS was sent asynchronously")
                .build();

        // Send asynchronously
        CompletableFuture<NotificationResult> emailFuture = service.sendAsync(email);
        CompletableFuture<NotificationResult> smsFuture = service.sendAsync(sms);

        // Wait for both to complete
        CompletableFuture.allOf(emailFuture, smsFuture)
                .thenRun(() -> {
                    NotificationResult emailResult = emailFuture.join();
                    NotificationResult smsResult = smsFuture.join();

                    System.out.println("  Email async: " + (emailResult.isSuccess() ? "✓ Success" : "✗ Failed"));
                    System.out.println("  SMS async: " + (smsResult.isSuccess() ? "✓ Success" : "✗ Failed"));
                })
                .join(); // Wait for completion

        System.out.println();
    }

    /**
     * Helper method to print notification results.
     */
    private static void printResult(String channelName, NotificationResult result) {
        if (result.isSuccess()) {
            System.out.println("  ✅ " + channelName + " sent successfully!");
            System.out.println("     Notification ID: " + result.getNotificationId());
            System.out.println("     Provider ID: " + result.getProviderId());
            System.out.println("     Sent at: " + result.getSentAt());
        } else {
            System.out.println("  ❌ " + channelName + " failed!");
            System.out.println("     Error: " + result.getErrorMessage());
            System.out.println("     Error Code: " + result.getErrorCode());
        }
    }
}
