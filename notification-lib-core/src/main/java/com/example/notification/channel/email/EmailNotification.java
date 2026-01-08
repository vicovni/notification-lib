package com.example.notification.channel.email;

import com.example.notification.core.BaseNotification;
import com.example.notification.core.ChannelType;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

/**
 * Email-specific notification.
 */
@Getter
public class EmailNotification extends BaseNotification {
    private final String subject;
    private final String htmlBody;
    private final String textBody;
    private final List<String> cc;
    private final List<String> bcc;
    private final String replyTo;
    private final List<EmailAttachment> attachments;

    private EmailNotification(Builder builder) {
        super(builder);
        this.subject = builder.subject;
        this.htmlBody = builder.htmlBody;
        this.textBody = builder.textBody;
        this.cc = builder.cc != null ? List.copyOf(builder.cc) : Collections.emptyList();
        this.bcc = builder.bcc != null ? List.copyOf(builder.bcc) : Collections.emptyList();
        this.replyTo = builder.replyTo;
        this.attachments = builder.attachments != null ? List.copyOf(builder.attachments) : Collections.emptyList();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for EmailNotification.
     */
    public static class Builder extends BaseNotification.Builder<Builder> {
        private String subject;
        private String htmlBody;
        private String textBody;
        private List<String> cc;
        private List<String> bcc;
        private String replyTo;
        private List<EmailAttachment> attachments;

        private Builder() {
            channelType(ChannelType.EMAIL);
        }

        @Override
        protected Builder self() {
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder htmlBody(String htmlBody) {
            this.htmlBody = htmlBody;
            return this;
        }

        public Builder textBody(String textBody) {
            this.textBody = textBody;
            return this;
        }

        public Builder cc(List<String> cc) {
            this.cc = cc;
            return this;
        }

        public Builder bcc(List<String> bcc) {
            this.bcc = bcc;
            return this;
        }

        public Builder replyTo(String replyTo) {
            this.replyTo = replyTo;
            return this;
        }

        public Builder attachments(List<EmailAttachment> attachments) {
            this.attachments = attachments;
            return this;
        }

        @Override
        public EmailNotification build() {
            // Set content to htmlBody or textBody if not explicitly set
            if (super.content == null) {
                if (htmlBody != null) {
                    content(htmlBody);
                } else if (textBody != null) {
                    content(textBody);
                }
            }
            return new EmailNotification(this);
        }
    }
}
