package com.indchat.shared.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageDto(
    UUID messageId,
    UUID chatId,
    UUID senderId,
    String content,
    MessageType messageType,
    String mediaUrl,
    MessageStatus status,
    Instant timestamp
) {
    public enum MessageType {
        TEXT, IMAGE, VIDEO, AUDIO, DOCUMENT
    }

    public enum MessageStatus {
        SENT, DELIVERED, READ
    }
}
