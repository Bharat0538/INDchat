package com.indchat.user.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record ContactDto(
    UUID id,
    @NotNull UUID contactUserId,
    String contactName,
    String actualName,
    String phoneNumber,
    String avatarUrl,
    String status,
    Instant addedAt
) {}
