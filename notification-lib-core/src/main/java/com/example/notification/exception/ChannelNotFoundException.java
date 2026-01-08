package com.example.notification.exception;

import com.example.notification.core.ChannelType;
import lombok.Getter;

/**
 * Exception thrown when a requested channel is not found or registered.
 */
@Getter
public class ChannelNotFoundException extends NotificationException {
    private final ChannelType channelType;

    public ChannelNotFoundException(ChannelType channelType) {
        super("Channel not found: " + channelType, ErrorCode.CHANNEL_NOT_FOUND);
        this.channelType = channelType;
    }

    public ChannelNotFoundException(String message, ChannelType channelType) {
        super(message, ErrorCode.CHANNEL_NOT_FOUND);
        this.channelType = channelType;
    }
}
