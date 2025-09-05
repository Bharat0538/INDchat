package com.indchat.message.controller;

import com.indchat.message.dto.MarkAsReadRequest;
import com.indchat.message.dto.TypingIndicatorDto;
import com.indchat.message.service.MessageService;
import com.indchat.shared.dto.MessageDto;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.util.Assert;

import java.util.UUID;

@Controller
public class MessageWebSocketController {

    private static final String USER_ID_KEY = "userId";
    private final MessageService messageService;

    public MessageWebSocketController(MessageService messageService) {
        this.messageService = messageService;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload MessageDto message, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromSession(headerAccessor);
        Assert.state(userId != null && userId.equals(message.senderId().toString()),
            "Unauthorized message send attempt");

        messageService.sendMessage(message);
    }

    @MessageMapping("/chat.markAsRead")
    public void markAsRead(@Payload MarkAsReadRequest request, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromSession(headerAccessor);
        Assert.state(userId != null, "Unauthorized read receipt attempt");

        messageService.markAsRead(
            request.chatId(),
            request.messageIds(),
            UUID.fromString(userId)
        );
    }

    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingIndicatorDto typing, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromSession(headerAccessor);
        if (userId != null && userId.equals(typing.userId().toString())) {
            messageService.handleTypingIndicator(typing);
        }
    }

    private String getUserIdFromSession(SimpMessageHeaderAccessor headerAccessor) {
        if (headerAccessor == null) return null;
        var sessionAttributes = headerAccessor.getSessionAttributes();
        if (sessionAttributes == null) return null;
        return (String) sessionAttributes.get(USER_ID_KEY);
    }
}
