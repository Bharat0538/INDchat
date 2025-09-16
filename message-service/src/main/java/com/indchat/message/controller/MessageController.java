package com.indchat.message.controller;

import com.indchat.message.security.UserPrincipal;
import com.indchat.message.service.MessageService;
import com.indchat.message.dto.InitiateChatRequest;
import com.indchat.message.dto.ChatDto;
import com.indchat.shared.dto.MessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {

    private final MessageService messageService;

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/chat/{chatId}")
    public ResponseEntity<List<MessageDto>> getMessageHistory(
            @PathVariable("chatId") String chatId,
            @RequestParam(value = "limit", defaultValue = "20") int limit,
            @RequestParam(value = "offset", defaultValue = "0") int offset,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID chatUuid = UUID.fromString(chatId);

        // TODO: Add authorization check - verify user is member of this chat
        List<MessageDto> messages = messageService.getMessageHistory(chatUuid, limit, offset);
        return ResponseEntity.ok(messages);
    }

    @PostMapping("/send")
    public ResponseEntity<MessageDto> sendMessage(
            @Valid @RequestBody MessageDto messageDto,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();

        // Ensure the sender ID matches the authenticated user
        MessageDto secureMessageDto = new MessageDto(
                messageDto.messageId(),
                messageDto.chatId(),
                user.getUserId(), // Use authenticated user's ID
                messageDto.content(),
                messageDto.messageType(),
                messageDto.mediaUrl(),
                messageDto.status(),
                messageDto.timestamp()
        );

        MessageDto sentMessage = messageService.sendMessage(secureMessageDto);
        return ResponseEntity.ok(sentMessage);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Message service is healthy");
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<UUID>> getUserConversations(Authentication authentication) {
        // Add comprehensive debugging
        logger.debug("Conversations endpoint called");
        logger.debug("Authentication object: {}", authentication);
        logger.debug("Authentication class: {}", authentication != null ? authentication.getClass().getSimpleName() : "null");
        logger.debug("Is authenticated: {}", authentication != null ? authentication.isAuthenticated() : "null");

        if (authentication == null) {
            logger.error("Authentication is null - JWT filter may not be working properly");
            return ResponseEntity.status(401).build();
        }

        try {
            Object principal = authentication.getPrincipal();
            logger.debug("Principal class: {}", principal.getClass().getSimpleName());
            logger.debug("Principal: {}", principal);

            UserPrincipal user = (UserPrincipal) principal;
            logger.debug("Successfully cast to UserPrincipal: {}", user);

            List<UUID> conversations = messageService.getUserConversations(user.getUserId());
            logger.debug("Retrieved {} conversations for user {}", conversations.size(), user.getUserId());

            return ResponseEntity.ok(conversations);
        } catch (ClassCastException e) {
            logger.error("Cannot cast principal to UserPrincipal", e);
            logger.error("Principal class was: {}", authentication.getPrincipal().getClass());
            return ResponseEntity.status(500).build();
        } catch (Exception e) {
            logger.error("Error in getUserConversations", e);
            return ResponseEntity.status(500).build();
        }
    }

    // Alternative endpoint that directly handles JWT token
    @GetMapping("/conversations-alt")
    public ResponseEntity<List<UUID>> getUserConversationsAlt(@RequestHeader("Authorization") String authHeader) {
        try {
            // Extract JWT token from Authorization header
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(null);
            }

            String jwt = authHeader.substring(7);

            // Manually validate token and extract user info
            com.indchat.shared.security.JwtUtil jwtUtil = new com.indchat.shared.security.JwtUtil("your-super-secret-jwt-key-for-indchat-application-2024");
            io.jsonwebtoken.Claims claims = jwtUtil.validateToken(jwt);

            UUID userId = UUID.fromString(claims.getSubject());
            System.out.println("Manually extracted userId: " + userId);

            List<UUID> conversations = messageService.getUserConversations(userId);
            return ResponseEntity.ok(conversations);

        } catch (Exception e) {
            System.out.println("Error in manual JWT processing: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(401).body(null);
        }
    }

    @PutMapping("/mark-read/{chatId}")
    public ResponseEntity<Void> markMessagesAsRead(
            @PathVariable("chatId") String chatId,
            @RequestBody List<String> messageIds,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID chatUuid = UUID.fromString(chatId);
        List<UUID> messageUuids = messageIds.stream()
                .map(UUID::fromString)
                .toList();

        messageService.markAsRead(chatUuid, messageUuids, user.getUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable("messageId") String messageId,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID messageUuid = UUID.fromString(messageId);

        // TODO: Add authorization check - verify user owns this message
        messageService.deleteMessage(messageUuid);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{messageId}")
    public ResponseEntity<MessageDto> updateMessage(
            @PathVariable("messageId") String messageId,
            @Valid @RequestBody MessageDto messageDto,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID messageUuid = UUID.fromString(messageId);

        // TODO: Add authorization check - verify user owns this message
        MessageDto updatedMessage = messageService.updateMessage(messageUuid, messageDto);
        return ResponseEntity.ok(updatedMessage);
    }

    @GetMapping("/search/{chatId}")
    public ResponseEntity<List<MessageDto>> searchMessages(
            @PathVariable("chatId") String chatId,
            @RequestParam("query") String query,
            @RequestParam(value = "limit", defaultValue = "20") int limit,
            @RequestParam(value = "offset", defaultValue = "0") int offset,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID chatUuid = UUID.fromString(chatId);

        // TODO: Add authorization check - verify user is member of this chat
        List<MessageDto> messages = messageService.searchMessages(chatUuid, query, limit, offset);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread")
    public ResponseEntity<List<MessageDto>> getUnreadMessages(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        List<MessageDto> unreadMessages = messageService.getUnreadMessages(user.getUserId());
        return ResponseEntity.ok(unreadMessages);
    }

    @GetMapping("/count/unread")
    public ResponseEntity<Long> getUnreadMessageCount(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        Long count = messageService.getUnreadMessageCount(user.getUserId());
        return ResponseEntity.ok(count);
    }

    @PostMapping("/initiate-chat")
    public ResponseEntity<ChatDto> initiateChat(
            @Valid @RequestBody InitiateChatRequest request,
            Authentication authentication) {

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();

        // Create or get existing chat between users
        ChatDto chat = messageService.initiateDirectChat(user.getUserId(), request.participantUserId());

        // Send initial message if provided
        if (request.initialMessage() != null && !request.initialMessage().trim().isEmpty()) {
            MessageDto initialMessage = messageService.sendDirectMessage(
                user.getUserId(),
                request.participantUserId(),
                request.initialMessage()
            );
        }

        return ResponseEntity.ok(chat);
    }

    @GetMapping("/chats")
    public ResponseEntity<List<ChatDto>> getUserChats(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        List<ChatDto> chats = messageService.getUserChats(user.getUserId());
        return ResponseEntity.ok(chats);
    }
}
