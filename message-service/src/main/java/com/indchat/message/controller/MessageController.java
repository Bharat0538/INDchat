package com.indchat.message.controller;

import com.indchat.message.security.UserPrincipal;
import com.indchat.message.service.MessageService;
import com.indchat.shared.dto.MessageDto;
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
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        List<UUID> conversations = messageService.getUserConversations(user.getUserId());
        return ResponseEntity.ok(conversations);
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
}
