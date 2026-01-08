package com.example.notification.channel.push;

import com.example.notification.core.BaseNotification;
import com.example.notification.core.ChannelType;
import lombok.Getter;

import java.util.Collections;
import java.util.Map;

/**
 * Push notification-specific notification.
 */
@Getter
public class PushNotification extends BaseNotification {
    private final String deviceToken;
    private final Platform platform;
    private final String title;
    private final String body;
    private final Integer badge;
    private final String sound;
    private final Map<String, String> data;
    private final String imageUrl;

    private PushNotification(Builder builder) {
        super(builder);
        this.deviceToken = builder.deviceToken;
        this.platform = builder.platform;
        this.title = builder.title;
        this.body = builder.body;
        this.badge = builder.badge;
        this.sound = builder.sound;
        this.data = builder.data != null ? Map.copyOf(builder.data) : Collections.emptyMap();
        this.imageUrl = builder.imageUrl;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for PushNotification.
     */
    public static class Builder extends BaseNotification.Builder<Builder> {
        private String deviceToken;
        private Platform platform;
        private String title;
        private String body;
        private Integer badge;
        private String sound;
        private Map<String, String> data;
        private String imageUrl;

        private Builder() {
            channelType(ChannelType.PUSH);
        }

        @Override
        protected Builder self() {
            return this;
        }

        public Builder deviceToken(String deviceToken) {
            this.deviceToken = deviceToken;
            return this;
        }

        public Builder platform(Platform platform) {
            this.platform = platform;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder badge(Integer badge) {
            this.badge = badge;
            return this;
        }

        public Builder sound(String sound) {
            this.sound = sound;
            return this;
        }

        public Builder data(Map<String, String> data) {
            this.data = data;
            return this;
        }

        public Builder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        @Override
        public PushNotification build() {
            // Set recipient to deviceToken if not explicitly set
            if (super.recipient == null && deviceToken != null) {
                recipient(deviceToken);
            }

            // Set content to body if not explicitly set
            if (super.content == null && body != null) {
                content(body);
            }

            return new PushNotification(this);
        }
    }
}
