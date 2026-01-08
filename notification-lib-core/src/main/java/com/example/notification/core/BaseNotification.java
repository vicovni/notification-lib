package com.example.notification.core;

import lombok.Getter;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Base implementation of the Notification interface.
 * Provides common functionality for all notification types.
 */
@Getter
public abstract class BaseNotification implements Notification {
    private final String id;
    private final String recipient;
    private final String content;
    private final ChannelType channelType;
    private final Map<String, Object> metadata;
    private final Priority priority;
    private final Instant scheduledAt;

    protected BaseNotification(Builder<?> builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID().toString();
        this.recipient = builder.recipient;
        this.content = builder.content;
        this.channelType = builder.channelType;
        this.metadata = builder.metadata != null ? Collections.unmodifiableMap(builder.metadata) : Collections.emptyMap();
        this.priority = builder.priority != null ? builder.priority : Priority.NORMAL;
        this.scheduledAt = builder.scheduledAt;
    }

    /**
     * Base builder for notifications.
     *
     * @param <T> the concrete builder type
     */
    public abstract static class Builder<T extends Builder<T>> {
        protected String id;
        protected String recipient;
        protected String content;
        protected ChannelType channelType;
        protected Map<String, Object> metadata;
        protected Priority priority;
        protected Instant scheduledAt;

        protected abstract T self();

        public T id(String id) {
            this.id = id;
            return self();
        }

        public T recipient(String recipient) {
            this.recipient = recipient;
            return self();
        }

        public T content(String content) {
            this.content = content;
            return self();
        }

        protected T channelType(ChannelType channelType) {
            this.channelType = channelType;
            return self();
        }

        public T metadata(Map<String, Object> metadata) {
            this.metadata = new HashMap<>(metadata);
            return self();
        }

        public T addMetadata(String key, Object value) {
            if (this.metadata == null) {
                this.metadata = new HashMap<>();
            }
            this.metadata.put(key, value);
            return self();
        }

        public T priority(Priority priority) {
            this.priority = priority;
            return self();
        }

        public T scheduledAt(Instant scheduledAt) {
            this.scheduledAt = scheduledAt;
            return self();
        }

        public abstract BaseNotification build();
    }
}
