package com.smart.tutor.operations.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class JsonLogFormatter {

    private final ObjectMapper objectMapper;

    public JsonLogFormatter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String format(String event, Map<String, Object> fields) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("event", event);
        payload.put("correlationId", CorrelationHolderBridge.correlationId());
        payload.put("requestId", RequestIdHolder.getOrGenerate());
        if (fields != null) {
            payload.putAll(fields);
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception exception) {
            return event;
        }
    }
}
