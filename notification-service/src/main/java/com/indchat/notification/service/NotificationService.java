package com.indchat.notification.service;

import com.indchat.shared.dto.MessageDto;
import com.indchat.shared.event.MessageEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final PushNotificationService pushNotificationService;

    public NotificationService(SimpMessagingTemplate messagingTemplate,
                              PushNotificationService pushNotificationService) {
        this.messagingTemplate = messagingTemplate;
        this.pushNotificationService = pushNotificationService;
    }

    @KafkaListener(topics = "message-events")
    public void handleMessageEvent(MessageEvent event) {
        if ("MESSAGE_SENT".equals(event.eventType())) {
            sendNotificationToUser(event.message());
        }
    }

    private void sendNotificationToUser(MessageDto message) {
        // Send WebSocket notification
        messagingTemplate.convertAndSendToUser(
            message.senderId().toString(),
            "/queue/notifications",
            new NotificationDto(
                "NEW_MESSAGE",
                "New message from " + message.senderId(),
                message.content()
            )
        );

        // Send push notification if user is offline
        pushNotificationService.sendPushNotification(message);
    }
}

record NotificationDto(String type, String title, String message) {}
