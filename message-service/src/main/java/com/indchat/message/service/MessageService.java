package com.indchat.message.service;

import com.indchat.message.dto.ChatDto;
import com.indchat.message.dto.ReadReceiptDto;
import com.indchat.message.dto.TypingIndicatorDto;
import com.indchat.message.entity.Message;
import com.indchat.message.exception.*;
import com.indchat.message.repository.MessageRepository;
import com.indchat.shared.dto.MessageDto;
import com.indchat.shared.event.MessageEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final MessageEventPublisher eventPublisher;

    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);

    public MessageService(MessageRepository messageRepository,
                         SimpMessagingTemplate messagingTemplate,
                         MessageEventPublisher eventPublisher) {
        this.messageRepository = messageRepository;
        this.messagingTemplate = messagingTemplate;
        this.eventPublisher = eventPublisher;
    }

    public MessageDto sendMessage(MessageDto messageDto) {
        try {
            validateMessageDto(messageDto);

            Message message = new Message(
                messageDto.chatId(),
                UUID.randomUUID(),
                messageDto.senderId(),
                messageDto.content(),
                messageDto.messageType().name(),
                messageDto.mediaUrl(),
                MessageDto.MessageStatus.SENT.name(),
                Instant.now()
            );

            message = messageRepository.save(message);
            MessageDto savedMessage = convertToDto(message);

            // Send WebSocket notification
            try {
                messagingTemplate.convertAndSend(
                    "/topic/chat/" + message.getId().getChatId(),
                    savedMessage
                );
            } catch (Exception e) {
                // Log but don't fail the message sending
                throw new MessageServiceException("Failed to send WebSocket notification", e);
            }

            // Publish event
            try {
                eventPublisher.publishMessageEvent(MessageEvent.messageSent(savedMessage));
            } catch (Exception e) {
                // Log but don't fail the message sending - event publishing is not critical
                logger.warn("Failed to publish message event for message: {}. Error: {}",
                           savedMessage.messageId(), e.getMessage());
            }

            return savedMessage;
        } catch (InvalidMessageDataException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            throw new MessageServiceException("Failed to send message", e);
        }
    }

    public List<MessageDto> getMessageHistory(UUID chatId, int limit, int offset) {
        try {
            validateChatId(chatId);
            validatePaginationParams(limit, offset);

            return messageRepository.findByChatIdOrderByTimestampDesc(chatId, limit)
                .stream()
                .map(this::convertToDto)
                .toList();
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to retrieve message history", e);
        }
    }

    public List<UUID> getUserConversations(UUID userId) {
        try {
            validateUserId(userId);

            List<Message> userMessages = messageRepository.findMessagesBySenderId(userId);

            return userMessages.stream()
                .map(message -> message.getId().getChatId())
                .distinct()
                .toList();
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to retrieve user conversations", e);
        }
    }

    public void deleteMessage(UUID messageId) {
        try {
            validateMessageId(messageId);

            Optional<Message> messageOpt = messageRepository.findByMessageId(messageId);
            if (messageOpt.isEmpty()) {
                throw new MessageNotFoundException("Message with ID " + messageId + " not found");
            }

            Message message = messageOpt.get();
            messageRepository.deleteByMessageIdAndChatId(
                message.getId().getChatId(),
                message.getId().getMessageId()
            );
        } catch (MessageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to delete message", e);
        }
    }

    public MessageDto updateMessage(UUID messageId, MessageDto messageDto) {
        try {
            validateMessageId(messageId);
            validateUpdateMessageDto(messageDto);

            Optional<Message> existingMessage = messageRepository.findByMessageId(messageId);
            if (existingMessage.isEmpty()) {
                throw new MessageNotFoundException("Message with ID " + messageId + " not found");
            }

            Message message = existingMessage.get();
            message.setContent(messageDto.content());
            message.setMessageType(messageDto.messageType().name());
            message.setMediaUrl(messageDto.mediaUrl());

            message = messageRepository.save(message);
            MessageDto updatedMessage = convertToDto(message);

            // Notify via WebSocket that message was updated
            try {
                messagingTemplate.convertAndSend(
                    "/topic/chat/" + message.getId().getChatId() + "/updated",
                    updatedMessage
                );
            } catch (Exception e) {
                // Log but don't fail the update
                throw new MessageServiceException("Failed to send WebSocket update notification", e);
            }

            return updatedMessage;
        } catch (MessageNotFoundException | InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to update message", e);
        }
    }

    public List<MessageDto> searchMessages(UUID chatId, String query, int limit, int offset) {
        try {
            validateChatId(chatId);
            validateSearchQuery(query);
            validatePaginationParams(limit, offset);

            // Get all messages from the chat (with a reasonable limit to avoid performance issues)
            List<Message> allMessages = messageRepository.findByChatIdOrderByTimestampDesc(chatId, 1000);

            // Filter messages that contain the search query (case-insensitive)
            List<MessageDto> filteredMessages = allMessages.stream()
                .filter(message -> message.getContent() != null &&
                                 message.getContent().toLowerCase().contains(query.toLowerCase()))
                .map(this::convertToDto)
                .toList();

            // Apply offset and limit manually
            int startIndex = Math.min(offset, filteredMessages.size());
            int endIndex = Math.min(startIndex + limit, filteredMessages.size());

            return filteredMessages.subList(startIndex, endIndex);
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to search messages", e);
        }
    }

    public List<MessageDto> getUnreadMessages(UUID userId) {
        try {
            validateUserId(userId);

            List<UUID> userConversations = getUserConversations(userId);

            return userConversations.stream()
                .flatMap(chatId -> {
                    try {
                        List<Message> unreadMessages = messageRepository.findMessagesByChatIdAndStatus(chatId, "SENT");
                        return unreadMessages.stream()
                            .filter(message -> !message.getSenderId().equals(userId))
                            .map(this::convertToDto);
                    } catch (Exception e) {
                        throw new MessageServiceException("Failed to retrieve unread messages for chat " + chatId, e);
                    }
                })
                .toList();
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to retrieve unread messages", e);
        }
    }

    public Long getUnreadMessageCount(UUID userId) {
        try {
            return (long) getUnreadMessages(userId).size();
        } catch (Exception e) {
            throw new MessageServiceException("Failed to get unread message count", e);
        }
    }

    public void handleTypingIndicator(TypingIndicatorDto typing) {
        try {
            validateTypingIndicator(typing);

            messagingTemplate.convertAndSend(
                "/topic/chat/" + typing.chatId() + "/typing",
                typing
            );
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to handle typing indicator", e);
        }
    }

    public void markAsRead(UUID chatId, List<UUID> messageIds, UUID userId) {
        try {
            validateChatId(chatId);
            validateUserId(userId);
            validateMessageIds(messageIds);

            List<Message> messages = messageRepository.findByIds(chatId, messageIds);

            if (messages.size() != messageIds.size()) {
                throw new MessageNotFoundException("Some messages were not found in chat " + chatId);
            }

            messages.forEach(message -> {
                message.setStatus(MessageDto.MessageStatus.READ.name());
                messageRepository.save(message);
            });

            // Notify sender via WebSocket
            try {
                messagingTemplate.convertAndSend(
                    "/user/" + userId + "/queue/read-receipt",
                    new ReadReceiptDto(chatId, messageIds, userId, Instant.now())
                );
            } catch (Exception e) {
                // Log but don't fail the mark as read operation
                throw new MessageServiceException("Failed to send read receipt notification", e);
            }
        } catch (MessageNotFoundException | InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to mark messages as read", e);
        }
    }

    // Validation methods
    private void validateMessageDto(MessageDto messageDto) {
        if (messageDto == null) {
            throw new InvalidMessageDataException("Message data cannot be null");
        }
        if (messageDto.chatId() == null) {
            throw new InvalidMessageDataException("Chat ID cannot be null");
        }
        if (messageDto.senderId() == null) {
            throw new InvalidMessageDataException("Sender ID cannot be null");
        }
        if (!StringUtils.hasText(messageDto.content()) && !StringUtils.hasText(messageDto.mediaUrl())) {
            throw new InvalidMessageDataException("Message must have either content or media URL");
        }
        if (messageDto.messageType() == null) {
            throw new InvalidMessageDataException("Message type cannot be null");
        }
        if (StringUtils.hasText(messageDto.content()) && messageDto.content().length() > 4000) {
            throw new InvalidMessageDataException("Message content cannot exceed 4000 characters");
        }
    }

    private void validateUpdateMessageDto(MessageDto messageDto) {
        if (messageDto == null) {
            throw new InvalidMessageDataException("Message data cannot be null");
        }
        if (!StringUtils.hasText(messageDto.content()) && !StringUtils.hasText(messageDto.mediaUrl())) {
            throw new InvalidMessageDataException("Message must have either content or media URL");
        }
        if (StringUtils.hasText(messageDto.content()) && messageDto.content().length() > 4000) {
            throw new InvalidMessageDataException("Message content cannot exceed 4000 characters");
        }
    }

    private void validateChatId(UUID chatId) {
        if (chatId == null) {
            throw new InvalidMessageDataException("Chat ID cannot be null");
        }
    }

    private void validateUserId(UUID userId) {
        if (userId == null) {
            throw new InvalidMessageDataException("User ID cannot be null");
        }
    }

    private void validateMessageId(UUID messageId) {
        if (messageId == null) {
            throw new InvalidMessageDataException("Message ID cannot be null");
        }
    }

    private void validateMessageIds(List<UUID> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            throw new InvalidMessageDataException("Message IDs list cannot be null or empty");
        }
        if (messageIds.contains(null)) {
            throw new InvalidMessageDataException("Message IDs list cannot contain null values");
        }
    }

    private void validatePaginationParams(int limit, int offset) {
        if (limit <= 0) {
            throw new InvalidMessageDataException("Limit must be greater than 0");
        }
        if (limit > 100) {
            throw new InvalidMessageDataException("Limit cannot exceed 100");
        }
        if (offset < 0) {
            throw new InvalidMessageDataException("Offset cannot be negative");
        }
    }

    private void validateSearchQuery(String query) {
        if (!StringUtils.hasText(query)) {
            throw new InvalidMessageDataException("Search query cannot be empty");
        }
        if (query.trim().length() < 2) {
            throw new InvalidMessageDataException("Search query must be at least 2 characters long");
        }
    }

    private void validateTypingIndicator(TypingIndicatorDto typing) {
        if (typing == null) {
            throw new InvalidMessageDataException("Typing indicator data cannot be null");
        }
        if (typing.chatId() == null) {
            throw new InvalidMessageDataException("Chat ID cannot be null in typing indicator");
        }
        if (typing.userId() == null) {
            throw new InvalidMessageDataException("User ID cannot be null in typing indicator");
        }
    }

    // New methods for chat initiation and direct messaging
    public ChatDto initiateDirectChat(UUID currentUserId, UUID participantUserId) {
        try {
            validateUserId(currentUserId);
            validateUserId(participantUserId);

            if (currentUserId.equals(participantUserId)) {
                throw new InvalidMessageDataException("Cannot create chat with yourself");
            }

            // Check if chat already exists between these users
            UUID existingChatId = findExistingDirectChat(currentUserId, participantUserId);

            if (existingChatId != null) {
                // Return existing chat
                return createChatDto(existingChatId, List.of(currentUserId, participantUserId));
            }

            // Create new chat ID
            UUID newChatId = UUID.randomUUID();

            // Create ChatDto for the new chat
            return createChatDto(newChatId, List.of(currentUserId, participantUserId));
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to initiate direct chat", e);
        }
    }

    public MessageDto sendDirectMessage(UUID senderId, UUID recipientId, String content) {
        try {
            validateUserId(senderId);
            validateUserId(recipientId);

            if (!StringUtils.hasText(content)) {
                throw new InvalidMessageDataException("Message content cannot be empty");
            }

            // Get or create chat between users
            ChatDto chat = initiateDirectChat(senderId, recipientId);

            // Create message DTO
            MessageDto messageDto = new MessageDto(
                UUID.randomUUID(),
                chat.chatId(),
                senderId,
                content.trim(),
                MessageDto.MessageType.TEXT,
                null,
                MessageDto.MessageStatus.SENT,
                Instant.now()
            );

            // Send the message using existing sendMessage method
            return sendMessage(messageDto);
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to send direct message", e);
        }
    }

    public List<ChatDto> getUserChats(UUID userId) {
        try {
            validateUserId(userId);

            // Get all conversations for the user
            List<UUID> conversationIds = getUserConversations(userId);

            return conversationIds.stream()
                .map(chatId -> {
                    try {
                        // Get the most recent message for this chat
                        List<Message> recentMessages = messageRepository.findByChatIdOrderByTimestampDesc(chatId, 1);

                        // Get all participants for this chat (simplified - just get from recent messages)
                        List<UUID> participants = getParticipantsForChat(chatId, userId);

                        String lastMessage = null;
                        Instant lastMessageTime = null;

                        if (!recentMessages.isEmpty()) {
                            Message recent = recentMessages.get(0);
                            lastMessage = recent.getContent();
                            lastMessageTime = recent.getTimestamp();
                        }

                        // Count unread messages for this chat
                        int unreadCount = countUnreadMessagesInChat(chatId, userId);

                        return new ChatDto(
                            chatId,
                            participants,
                            "DIRECT", // For now, assume all chats are direct
                            lastMessage,
                            lastMessageTime,
                            unreadCount > 0,
                            unreadCount,
                            lastMessageTime != null ? lastMessageTime : Instant.now()
                        );
                    } catch (Exception e) {
                        logger.warn("Failed to create ChatDto for chatId: {}. Error: {}", chatId, e.getMessage());
                        return null;
                    }
                })
                .filter(chat -> chat != null)
                .toList();
        } catch (InvalidMessageDataException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageServiceException("Failed to retrieve user chats", e);
        }
    }

    // Helper methods for chat functionality
    private UUID findExistingDirectChat(UUID user1Id, UUID user2Id) {
        try {
            // Get conversations for both users
            List<UUID> user1Conversations = getUserConversations(user1Id);
            List<UUID> user2Conversations = getUserConversations(user2Id);

            // Find common conversations
            return user1Conversations.stream()
                .filter(user2Conversations::contains)
                .filter(chatId -> {
                    // Verify this is a direct chat between exactly these two users
                    List<UUID> participants = getParticipantsForChat(chatId, user1Id);
                    return participants.size() == 2 &&
                           participants.contains(user1Id) &&
                           participants.contains(user2Id);
                })
                .findFirst()
                .orElse(null);
        } catch (Exception e) {
            logger.warn("Error finding existing direct chat between users {} and {}: {}",
                       user1Id, user2Id, e.getMessage());
            return null;
        }
    }

    private ChatDto createChatDto(UUID chatId, List<UUID> participants) {
        return new ChatDto(
            chatId,
            participants,
            "DIRECT",
            null, // No last message for new chat
            null, // No last message time for new chat
            false, // No unread messages for new chat
            0, // Zero unread count for new chat
            Instant.now() // Created now
        );
    }

    private List<UUID> getParticipantsForChat(UUID chatId, UUID excludeUserId) {
        try {
            // Get messages from this chat and extract unique sender IDs
            List<Message> chatMessages = messageRepository.findByChatIdOrderByTimestampDesc(chatId, 100);

            List<UUID> participants = chatMessages.stream()
                .map(Message::getSenderId)
                .distinct()
                .toList();

            // Always include the current user in participants
            if (!participants.contains(excludeUserId)) {
                participants = new java.util.ArrayList<>(participants);
                participants.add(excludeUserId);
            }

            return participants;
        } catch (Exception e) {
            logger.warn("Error getting participants for chat {}: {}", chatId, e.getMessage());
            return List.of(excludeUserId); // Return at least the current user
        }
    }

    private int countUnreadMessagesInChat(UUID chatId, UUID userId) {
        try {
            List<Message> unreadMessages = messageRepository.findMessagesByChatIdAndStatus(chatId, "SENT");
            return (int) unreadMessages.stream()
                .filter(message -> !message.getSenderId().equals(userId))
                .count();
        } catch (Exception e) {
            logger.warn("Error counting unread messages for chat {} and user {}: {}",
                       chatId, userId, e.getMessage());
            return 0;
        }
    }

    private MessageDto convertToDto(Message message) {
        return new MessageDto(
            message.getId().getMessageId(),
            message.getId().getChatId(),
            message.getSenderId(),
            message.getContent(),
            MessageDto.MessageType.valueOf(message.getMessageType()),
            message.getMediaUrl(),
            MessageDto.MessageStatus.valueOf(message.getStatus()),
            message.getTimestamp()
        );
    }
}
