package com.indchat.auth.dto;

import java.util.UUID;

public record AuthResponse(
    UUID id,
    String phoneNumber,
    String name,
    String avatarUrl,
    String token
) {}
