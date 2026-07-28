package com.smart.tutor.integration.dto;

import java.util.Map;

public record ClientRequest(
        String uri,
        HttpMethodType method,
        Map<String, String> headers,
        Object body) {

    public ClientRequest {
        headers = headers == null ? Map.of() : Map.copyOf(headers);
    }
}
