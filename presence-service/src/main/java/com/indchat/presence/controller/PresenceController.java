package com.indchat.presence.controller;

import com.indchat.presence.service.PresenceService;
import com.indchat.presence.dto.UserPresence;
import com.indchat.presence.dto.HeartbeatMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/presence")
public class PresenceController {

    private final PresenceService presenceService;

    public PresenceController(PresenceService presenceService) {
        this.presenceService = presenceService;
    }

    @PostMapping("/online/{userId}")
    public void userOnline(@PathVariable UUID userId) {
        presenceService.userOnline(userId);
    }

    @PostMapping("/offline/{userId}")
    public void userOffline(@PathVariable UUID userId) {
        presenceService.userOffline(userId);
    }

    @GetMapping("/status/{userId}")
    public UserPresence getUserPresence(@PathVariable UUID userId) {
        return presenceService.getUserPresence(userId);
    }

    @MessageMapping("/presence/heartbeat")
    public void handleHeartbeat(@Payload HeartbeatMessage message) {
        presenceService.updateLastSeen(message.userId());
    }
}
