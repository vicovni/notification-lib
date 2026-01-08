package com.example.notification.channel;

import com.example.notification.core.ChannelType;
import com.example.notification.core.NotificationChannel;
import com.example.notification.exception.ChannelNotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry for managing notification channels.
 * Allows registering and retrieving channels by type.
 */
@Slf4j
public class NotificationChannelRegistry {
    private final Map<ChannelType, NotificationChannel> channels = new ConcurrentHashMap<>();

    /**
     * Registers a notification channel.
     *
     * @param channel the channel to register
     */
    public void registerChannel(NotificationChannel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null");
        }

        ChannelType type = channel.getType();
        if (channels.containsKey(type)) {
            log.warn("Overwriting existing channel for type: {}", type);
        }

        channels.put(type, channel);
        log.info("Registered channel: {}", type);
    }

    /**
     * Gets a channel by type.
     *
     * @param type the channel type
     * @return the channel
     * @throws ChannelNotFoundException if channel not found
     */
    public NotificationChannel getChannel(ChannelType type) {
        NotificationChannel channel = channels.get(type);
        if (channel == null) {
            throw new ChannelNotFoundException(type);
        }
        return channel;
    }

    /**
     * Checks if a channel is registered.
     *
     * @param type the channel type
     * @return true if registered, false otherwise
     */
    public boolean hasChannel(ChannelType type) {
        return channels.containsKey(type);
    }

    /**
     * Unregisters a channel.
     *
     * @param type the channel type
     */
    public void unregisterChannel(ChannelType type) {
        NotificationChannel removed = channels.remove(type);
        if (removed != null) {
            log.info("Unregistered channel: {}", type);
        }
    }

    /**
     * Gets all registered channel types.
     *
     * @return set of registered channel types
     */
    public java.util.Set<ChannelType> getRegisteredChannels() {
        return channels.keySet();
    }
}
