package com.indchat.message.service;

import com.indchat.shared.event.MessageEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageEventPublisher {

    private static final String TOPIC = "message-events";
    private final KafkaTemplate<String, MessageEvent> kafkaTemplate;

    public MessageEventPublisher(KafkaTemplate<String, MessageEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishMessageEvent(MessageEvent event) {
        kafkaTemplate.send(TOPIC, event.message().chatId().toString(), event);
    }
}
