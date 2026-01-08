package com.example.notification.channel.email;

import lombok.Builder;
import lombok.Getter;

/**
 * Represents an email attachment.
 */
@Getter
@Builder
public class EmailAttachment {
    /**
     * Filename of the attachment
     */
    private final String filename;

    /**
     * MIME type (e.g., "application/pdf", "image/png")
     */
    private final String mimeType;

    /**
     * Content of the attachment as bytes
     */
    private final byte[] content;

    /**
     * Optional content ID for inline attachments
     */
    private final String contentId;
}
