package com.smart.tutor.integration.gateway.dto;

import com.smart.tutor.integration.dto.HttpMethodType;

import java.util.Map;

public record GatewayRequest(
        String targetServiceId,
        String path,
        HttpMethodType method,
        Map<String, String> headers,
        Object body) {

    public GatewayRequest {
        headers = headers == null ? Map.of() : Map.copyOf(headers);
    }
}
