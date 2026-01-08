package com.example.notification.provider.sendgrid;

import lombok.Builder;
import lombok.Getter;

/**
 * Configuration for SendGrid email provider.
 */
@Getter
@Builder
public class SendGridConfig {
    /**
     * SendGrid API key
     */
    private final String apiKey;

    /**
     * From email address
     */
    private final String fromEmail;

    /**
     * From name (optional)
     */
    private final String fromName;
}
