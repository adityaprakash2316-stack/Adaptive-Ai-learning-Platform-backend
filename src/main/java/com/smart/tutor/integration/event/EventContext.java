package com.smart.tutor.integration.event;

import java.util.Map;

public record EventContext(
        EventMetadata metadata,
        Map<String, Object> payload) {

    public EventContext {
        payload = payload == null ? Map.of() : Map.copyOf(payload);
    }
}
