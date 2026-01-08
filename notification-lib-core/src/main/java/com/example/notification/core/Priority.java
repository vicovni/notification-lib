package com.example.notification.core;

/**
 * Priority levels for notifications.
 */
public enum Priority {
    /**
     * Low priority - can be delayed
     */
    LOW,

    /**
     * Normal priority - default
     */
    NORMAL,

    /**
     * High priority - should be sent as soon as possible
     */
    HIGH,

    /**
     * Critical priority - requires immediate attention
     */
    CRITICAL
}
