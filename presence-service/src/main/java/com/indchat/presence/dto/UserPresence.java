package com.indchat.presence.dto;

import com.indchat.shared.dto.UserDto.UserStatus;
import java.time.Instant;
import java.util.UUID;

public record UserPresence(UUID userId, UserStatus status, Instant lastSeen) {}
