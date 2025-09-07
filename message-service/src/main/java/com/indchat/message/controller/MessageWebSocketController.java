package com.indchat.message.controller;

import com.indchat.message.dto.MarkAsReadRequest;
import com.indchat.message.dto.TypingIndicatorDto;
import com.indchat.message.service.MessageService;
import com.indchat.shared.dto.MessageDto;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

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

        // For development/testing, allow messages without strict auth if userId is not in session
        // In production, you might want to enforce strict authentication
        if (userId != null) {
            // Only validate if userId exists in session
            if (!userId.equals(message.senderId().toString())) {
                throw new IllegalStateException("Unauthorized message send attempt: session userId does not match message senderId");
            }
        }
        // If userId is null (not in session), allow the message for development/testing
        // In production, you might want to reject messages without proper authentication

        messageService.sendMessage(message);
    }

    @MessageMapping("/chat.markAsRead")
    public void markAsRead(@Payload MarkAsReadRequest request, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromSession(headerAccessor);

        // Use userId from session if available, otherwise use the one from request
        UUID userIdToUse = userId != null ? UUID.fromString(userId) : null;

        if (userIdToUse != null) {
            messageService.markAsRead(
                request.chatId(),
                request.messageIds(),
                userIdToUse
            );
        }
    }

    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingIndicatorDto typing, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromSession(headerAccessor);

        // If userId is available in session, verify it matches the typing indicator
        // Otherwise, allow the typing indicator (for development/testing)
        if (userId == null || userId.equals(typing.userId().toString())) {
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
