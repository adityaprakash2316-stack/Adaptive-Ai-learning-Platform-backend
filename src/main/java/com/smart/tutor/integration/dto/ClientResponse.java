package com.smart.tutor.integration.dto;

import java.util.Map;

public record ClientResponse(
        int statusCode,
        Map<String, String> headers,
        String rawBody) {

    public boolean isSuccessful() {
        return statusCode >= 200 && statusCode < 300;
    }
}
