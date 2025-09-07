package com.indchat.message.service;

import com.indchat.shared.event.MessageEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(MessageEventPublisher.class);
    private static final String TOPIC = "message-events";
    private final KafkaTemplate<String, MessageEvent> kafkaTemplate;

    public MessageEventPublisher(KafkaTemplate<String, MessageEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishMessageEvent(MessageEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.message().chatId().toString(), event);
            logger.debug("Successfully published message event for chat: {}", event.message().chatId());
        } catch (Exception e) {
            // Log the error but don't fail the message sending process
            logger.warn("Failed to publish message event to Kafka for chat: {}. Error: {}",
                       event.message().chatId(), e.getMessage());
            // In production, you might want to store this in a dead letter queue or retry mechanism
        }
    }
}
