package com.indchat.message.service;

import com.indchat.message.dto.ReadReceiptDto;
import com.indchat.message.dto.TypingIndicatorDto;
import com.indchat.message.entity.Message;
import com.indchat.message.repository.MessageRepository;
import com.indchat.shared.dto.MessageDto;
import com.indchat.shared.event.MessageEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final MessageEventPublisher eventPublisher;

    public MessageService(MessageRepository messageRepository,
                         SimpMessagingTemplate messagingTemplate,
                         MessageEventPublisher eventPublisher) {
        this.messageRepository = messageRepository;
        this.messagingTemplate = messagingTemplate;
        this.eventPublisher = eventPublisher;
    }

    public MessageDto sendMessage(MessageDto messageDto) {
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

        messagingTemplate.convertAndSend(
            "/topic/chat/" + message.getId().getChatId(),
            savedMessage
        );

        eventPublisher.publishMessageEvent(MessageEvent.messageSent(savedMessage));
        return savedMessage;
    }

    public List<MessageDto> getMessageHistory(UUID chatId, int limit, int offset) {
        return messageRepository.findByChatIdOrderByTimestampDesc(chatId, limit, offset)
            .stream()
            .map(this::convertToDto)
            .toList();
    }

    public void handleTypingIndicator(TypingIndicatorDto typing) {
        // Broadcast typing indicator to all users in the chat
        messagingTemplate.convertAndSend(
            "/topic/chat/" + typing.chatId() + "/typing",
            typing
        );
    }

    public void markAsRead(UUID chatId, List<UUID> messageIds, UUID userId) {
        List<Message> messages = messageRepository.findByIds(chatId, messageIds);

        messages.forEach(message -> {
            message.setStatus(MessageDto.MessageStatus.READ.name());
            messageRepository.save(message);
        });

        // Notify sender via WebSocket
        messagingTemplate.convertAndSend(
            "/user/" + userId + "/queue/read-receipt",
            new ReadReceiptDto(chatId, messageIds, userId, Instant.now())
        );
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
