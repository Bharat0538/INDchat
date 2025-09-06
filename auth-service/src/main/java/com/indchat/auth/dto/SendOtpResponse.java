package com.indchat.auth.dto;

public record SendOtpResponse(
    String message,
    String otp  // For testing purposes only - remove in production
) {}
