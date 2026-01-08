package com.example.notification.core;

import java.time.Instant;
import java.util.Map;

/**
 * Base interface for all notifications.
 * Represents a generic notification that can be sent through any channel.
 */
public interface Notification {
    /**
     * Gets the unique identifier for this notification.
     *
     * @return the notification ID
     */
    String getId();

    /**
     * Gets the recipient of the notification.
     * Format depends on the channel (email address, phone number, device token, etc.)
     *
     * @return the recipient identifier
     */
    String getRecipient();

    /**
     * Gets the main content of the notification.
     *
     * @return the notification content
     */
    String getContent();

    /**
     * Gets the channel type for this notification.
     *
     * @return the channel type
     */
    ChannelType getChannelType();

    /**
     * Gets additional metadata associated with this notification.
     *
     * @return map of metadata key-value pairs
     */
    Map<String, Object> getMetadata();

    /**
     * Gets the priority of this notification.
     *
     * @return the priority level
     */
    Priority getPriority();

    /**
     * Gets the scheduled time for this notification.
     * If null, the notification should be sent immediately.
     *
     * @return the scheduled time, or null for immediate sending
     */
    Instant getScheduledAt();
}
