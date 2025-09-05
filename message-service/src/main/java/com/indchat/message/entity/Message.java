package com.indchat.message.entity;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.mapping.Column;

import java.time.Instant;
import java.util.UUID;

@Table("messages")
public class Message {

    @PrimaryKey
    private MessagePrimaryKey id;

    @Column("sender_id")
    private UUID senderId;

    @Column("content")
    private String content;

    @Column("message_type")
    private String messageType;

    @Column("media_url")
    private String mediaUrl;

    @Column("status")
    private String status;

    @Column("timestamp")
    private Instant timestamp;

    // Constructors, getters, and setters
    public Message() {}

    public Message(UUID chatId, UUID messageId, UUID senderId, String content,
                   String messageType, String mediaUrl, String status, Instant timestamp) {
        this.id = new MessagePrimaryKey(chatId, messageId);
        this.senderId = senderId;
        this.content = content;
        this.messageType = messageType;
        this.mediaUrl = mediaUrl;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Getters and setters
    public MessagePrimaryKey getId() { return id; }
    public void setId(MessagePrimaryKey id) { this.id = id; }

    public UUID getSenderId() { return senderId; }
    public void setSenderId(UUID senderId) { this.senderId = senderId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
