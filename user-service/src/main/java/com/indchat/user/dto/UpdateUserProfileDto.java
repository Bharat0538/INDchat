package com.indchat.user.dto;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileDto(
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    String name,

    String avatarUrl,

    @Size(max = 500, message = "Bio must not exceed 500 characters")
    String bio,

    @Size(max = 20, message = "Status must not exceed 20 characters")
    String status
) {}
