package com.example.notification.provider.twilio;

import lombok.Builder;
import lombok.Getter;

/**
 * Configuration for Twilio SMS provider.
 */
@Getter
@Builder
public class TwilioConfig {
    /**
     * Twilio Account SID
     */
    private final String accountSid;

    /**
     * Twilio Auth Token
     */
    private final String authToken;

    /**
     * From phone number (E.164 format)
     */
    private final String fromNumber;
}
