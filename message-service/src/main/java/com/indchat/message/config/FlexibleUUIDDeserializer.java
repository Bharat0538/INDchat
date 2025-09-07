package com.indchat.message.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.UUID;

public class FlexibleUUIDDeserializer extends JsonDeserializer<UUID> {

    @Override
    public UUID deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        // If it's already a valid UUID format, parse it normally
        if (isValidUUIDFormat(value)) {
            return UUID.fromString(value);
        }

        // Otherwise, generate a UUID from the string hash
        // This ensures consistent UUIDs for the same input string
        return UUID.nameUUIDFromBytes(value.getBytes());
    }

    private boolean isValidUUIDFormat(String value) {
        return value.length() == 36 && value.charAt(8) == '-' && value.charAt(13) == '-'
               && value.charAt(18) == '-' && value.charAt(23) == '-';
    }
}
