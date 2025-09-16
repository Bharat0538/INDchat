package com.indchat.message.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChatDto(
    UUID chatId,
    List<UUID> participantIds,
    String chatType, // "DIRECT" or "GROUP"
    String lastMessage,
    Instant lastMessageTime,
    boolean hasUnreadMessages,
    int unreadCount,
    Instant createdAt
) {}
