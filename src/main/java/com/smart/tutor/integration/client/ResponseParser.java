package com.smart.tutor.integration.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.integration.exception.ClientException;
import org.springframework.stereotype.Component;

@Component
public class ResponseParser {

    private final ObjectMapper objectMapper;

    public ResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <T> T parse(String rawBody, Class<T> targetType) {
        if (rawBody == null || rawBody.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(rawBody, targetType);
        } catch (Exception exception) {
            throw new ClientException("Failed to parse response body", 0, exception);
        }
    }
}
