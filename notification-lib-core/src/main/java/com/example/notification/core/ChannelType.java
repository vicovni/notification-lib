package com.example.notification.core;

/**
 * Enumeration of available notification channels.
 */
public enum ChannelType {
    /**
     * Email notifications
     */
    EMAIL,

    /**
     * SMS notifications
     */
    SMS,

    /**
     * Push notifications (mobile/web)
     */
    PUSH,

    /**
     * Slack notifications
     */
    SLACK
}
