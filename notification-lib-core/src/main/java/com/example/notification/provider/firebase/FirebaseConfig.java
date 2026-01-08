package com.example.notification.provider.firebase;

import lombok.Builder;
import lombok.Getter;

/**
 * Configuration for Firebase Cloud Messaging provider.
 */
@Getter
@Builder
public class FirebaseConfig {
    /**
     * Firebase project ID
     */
    private final String projectId;

    /**
     * Path to Firebase credentials JSON file
     */
    private final String credentialsPath;
}
