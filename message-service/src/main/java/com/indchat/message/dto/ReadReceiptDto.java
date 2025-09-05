package com.indchat.message.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReadReceiptDto(UUID chatId, List<UUID> messageIds, UUID userId, Instant timestamp) {}
