package com.indchat.group.dto;

import java.time.Instant;
import java.util.UUID;

public record GroupDto(
    UUID id,
    String name,
    String description,
    String avatarUrl,
    UUID createdBy,
    Instant createdAt,
    int memberCount
) {}
