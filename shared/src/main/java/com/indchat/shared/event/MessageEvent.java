package com.indchat.shared.event;

import com.indchat.shared.dto.MessageDto;
import java.time.Instant;
import java.util.UUID;

public record MessageEvent(
    UUID eventId,
    String eventType,
    MessageDto message,
    Instant timestamp
) {
    public static MessageEvent messageSent(MessageDto message) {
        return new MessageEvent(
            UUID.randomUUID(),
            "MESSAGE_SENT",
            message,
            Instant.now()
        );
    }
}
