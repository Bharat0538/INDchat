package com.indchat.message.dto;

import java.util.List;
import java.util.UUID;

public record MarkAsReadRequest(UUID chatId, List<UUID> messageIds) {}
