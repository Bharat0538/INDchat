package com.indchat.message.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.indchat.message.config.FlexibleUUIDDeserializer;

import java.util.List;
import java.util.UUID;

public record MarkAsReadRequest(
    @JsonDeserialize(using = FlexibleUUIDDeserializer.class)
    UUID chatId,

    @JsonDeserialize(contentUsing = FlexibleUUIDDeserializer.class)
    List<UUID> messageIds
) {}
