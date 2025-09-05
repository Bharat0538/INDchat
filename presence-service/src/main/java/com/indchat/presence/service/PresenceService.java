package com.indchat.presence.service;

import com.indchat.presence.dto.UserPresence;
import com.indchat.shared.dto.UserDto.UserStatus;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class PresenceService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    public PresenceService(RedisTemplate<String, Object> redisTemplate,
                          SimpMessagingTemplate messagingTemplate) {
        this.redisTemplate = redisTemplate;
        this.messagingTemplate = messagingTemplate;
    }

    public void userOnline(UUID userId) {
        String key = "presence:" + userId;
        UserPresence presence = new UserPresence(userId, UserStatus.ONLINE, Instant.now());

        redisTemplate.opsForValue().set(key, presence, Duration.ofMinutes(5));

        // Broadcast user online status
        messagingTemplate.convertAndSend("/topic/presence", presence);
    }

    public void userOffline(UUID userId) {
        String key = "presence:" + userId;
        UserPresence presence = new UserPresence(userId, UserStatus.OFFLINE, Instant.now());

        redisTemplate.opsForValue().set(key, presence, Duration.ofDays(30));

        // Broadcast user offline status
        messagingTemplate.convertAndSend("/topic/presence", presence);
    }

    public void updateLastSeen(UUID userId) {
        String key = "presence:" + userId;
        UserPresence currentPresence = (UserPresence) redisTemplate.opsForValue().get(key);

        if (currentPresence != null) {
            UserPresence updatedPresence = new UserPresence(
                userId,
                currentPresence.status(),
                Instant.now()
            );
            redisTemplate.opsForValue().set(key, updatedPresence, Duration.ofMinutes(5));
        }
    }

    public UserPresence getUserPresence(UUID userId) {
        String key = "presence:" + userId;
        UserPresence presence = (UserPresence) redisTemplate.opsForValue().get(key);

        if (presence == null) {
            return new UserPresence(
                userId,
                UserStatus.OFFLINE,
                Instant.now().minus(1, ChronoUnit.DAYS)
            );
        }

        return presence;
    }
}
