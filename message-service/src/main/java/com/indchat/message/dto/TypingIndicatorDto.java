package com.indchat.message.dto;

import java.util.UUID;

public record TypingIndicatorDto(UUID chatId, UUID userId, boolean isTyping) {}
