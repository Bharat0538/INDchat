package com.indchat.message.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record InitiateChatRequest(
    @NotNull UUID participantUserId,
    String initialMessage
) {}
