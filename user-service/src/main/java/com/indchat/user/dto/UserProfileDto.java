package com.indchat.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;
import java.util.UUID;

public record UserProfileDto(
    UUID id,
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Invalid phone number format")
    String phoneNumber,

    @NotBlank(message = "Name is required")
    String name,

    String avatarUrl,
    String bio,
    Instant lastSeen,
    String status,
    Instant createdAt,
    Instant updatedAt
) {}
