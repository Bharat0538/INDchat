package com.indchat.auth.dto;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
    UUID id,
    String phoneNumber,
    String name,
    String avatarUrl,
    Instant lastSeen,
    String status
) {}
