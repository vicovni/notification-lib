package com.example.notification.channel.push;

/**
 * Push notification platform types.
 */
public enum Platform {
    /**
     * iOS devices (Apple Push Notification service - APNs)
     */
    IOS,

    /**
     * Android devices (Firebase Cloud Messaging - FCM)
     */
    ANDROID,

    /**
     * Web browsers (Web Push)
     */
    WEB
}
