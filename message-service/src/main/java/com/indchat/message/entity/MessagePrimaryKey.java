package com.indchat.message.entity;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

import java.util.UUID;

@PrimaryKeyClass
public class MessagePrimaryKey {

    @PrimaryKeyColumn(type = PrimaryKeyType.PARTITIONED, name = "chat_id")
    private UUID chatId;

    @PrimaryKeyColumn(type = PrimaryKeyType.CLUSTERED, name = "message_id")
    private UUID messageId;

    public MessagePrimaryKey() {}

    public MessagePrimaryKey(UUID chatId, UUID messageId) {
        this.chatId = chatId;
        this.messageId = messageId;
    }

    // Getters, setters, equals, and hashCode
    public UUID getChatId() { return chatId; }
    public void setChatId(UUID chatId) { this.chatId = chatId; }

    public UUID getMessageId() { return messageId; }
    public void setMessageId(UUID messageId) { this.messageId = messageId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MessagePrimaryKey that)) return false;
        return chatId.equals(that.chatId) && messageId.equals(that.messageId);
    }

    @Override
    public int hashCode() {
        return chatId.hashCode() + messageId.hashCode();
    }
}
