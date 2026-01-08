package com.example.notification.channel.sms;

import com.example.notification.core.BaseNotification;
import com.example.notification.core.ChannelType;
import lombok.Getter;

/**
 * SMS-specific notification.
 */
@Getter
public class SmsNotification extends BaseNotification {
    private final String phoneNumber;
    private final String message;
    private final String from;

    private SmsNotification(Builder builder) {
        super(builder);
        this.phoneNumber = builder.phoneNumber;
        this.message = builder.message;
        this.from = builder.from;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for SmsNotification.
     */
    public static class Builder extends BaseNotification.Builder<Builder> {
        private String phoneNumber;
        private String message;
        private String from;

        private Builder() {
            channelType(ChannelType.SMS);
        }

        @Override
        protected Builder self() {
            return this;
        }

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder from(String from) {
            this.from = from;
            return this;
        }

        @Override
        public SmsNotification build() {
            // Set recipient to phoneNumber if not explicitly set
            if (super.recipient == null && phoneNumber != null) {
                recipient(phoneNumber);
            }

            // Set content to message if not explicitly set
            if (super.content == null && message != null) {
                content(message);
            }

            return new SmsNotification(this);
        }
    }
}
