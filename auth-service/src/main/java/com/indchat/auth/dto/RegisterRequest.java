package com.indchat.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Invalid phone number format")
    String phoneNumber,

    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "OTP is required")
    @Pattern(regexp = "^\\d{6}$", message = "Invalid OTP format")
    String otp
) {}
