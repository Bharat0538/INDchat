package com.indchat.auth.dto;

import java.util.UUID;

public record CreateUserRequest(
    UUID userId,
    String phoneNumber,
    String name
) {}
