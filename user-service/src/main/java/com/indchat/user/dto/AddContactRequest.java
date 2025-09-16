package com.indchat.user.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddContactRequest(
    @NotNull UUID contactUserId,
    @Size(max = 100, message = "Contact name must not exceed 100 characters")
    String contactName
) {}
