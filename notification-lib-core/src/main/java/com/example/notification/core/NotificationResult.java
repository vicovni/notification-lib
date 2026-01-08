package com.example.notification.core;

import com.example.notification.exception.ErrorCode;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

/**
 * Represents the result of a notification send operation.
 * This is a Result type that encapsulates both success and failure cases.
 */
@Getter
@Builder
public class NotificationResult {
    /**
     * The ID of the notification that was sent
     */
    private final String notificationId;

    /**
     * Whether the notification was sent successfully
     */
    private final boolean success;

    /**
     * The provider's message ID (if successful)
     */
    private final String providerId;

    /**
     * When the notification was sent
     */
    @Builder.Default
    private final Instant sentAt = Instant.now();

    /**
     * Error message (if failed)
     */
    private final String errorMessage;

    /**
     * Error code (if failed)
     */
    private final ErrorCode errorCode;

    /**
     * Raw response from the provider
     */
    @Builder.Default
    private final Map<String, Object> providerResponse = Collections.emptyMap();

    /**
     * Creates a successful result.
     *
     * @param notificationId the notification ID
     * @param providerId     the provider's message ID
     * @return a success result
     */
    public static NotificationResult success(String notificationId, String providerId) {
        return NotificationResult.builder()
                .notificationId(notificationId)
                .success(true)
                .providerId(providerId)
                .build();
    }

    /**
     * Creates a successful result with provider response.
     *
     * @param notificationId   the notification ID
     * @param providerId       the provider's message ID
     * @param providerResponse the provider's response
     * @return a success result
     */
    public static NotificationResult success(String notificationId, String providerId,
                                             Map<String, Object> providerResponse) {
        return NotificationResult.builder()
                .notificationId(notificationId)
                .success(true)
                .providerId(providerId)
                .providerResponse(providerResponse)
                .build();
    }

    /**
     * Creates a failure result.
     *
     * @param notificationId the notification ID
     * @param errorMessage   the error message
     * @param errorCode      the error code
     * @return a failure result
     */
    public static NotificationResult failure(String notificationId, String errorMessage, ErrorCode errorCode) {
        return NotificationResult.builder()
                .notificationId(notificationId)
                .success(false)
                .errorMessage(errorMessage)
                .errorCode(errorCode)
                .build();
    }

    /**
     * Creates a failure result from an exception.
     *
     * @param notificationId the notification ID
     * @param throwable      the exception
     * @return a failure result
     */
    public static NotificationResult failure(String notificationId, Throwable throwable) {
        return NotificationResult.builder()
                .notificationId(notificationId)
                .success(false)
                .errorMessage(throwable.getMessage())
                .errorCode(ErrorCode.INTERNAL_ERROR)
                .build();
    }
}
