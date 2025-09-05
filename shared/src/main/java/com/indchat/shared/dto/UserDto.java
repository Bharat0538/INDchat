package com.indchat.shared.dto;

import java.time.Instant;
import java.util.UUID;

public record UserDto(
    UUID id,
    String phoneNumber,
    String name,
    String avatarUrl,
    Instant createdAt,
    Instant lastSeen,
    UserStatus status
) {
    public enum UserStatus {
        ONLINE, OFFLINE, AWAY
    }
}
