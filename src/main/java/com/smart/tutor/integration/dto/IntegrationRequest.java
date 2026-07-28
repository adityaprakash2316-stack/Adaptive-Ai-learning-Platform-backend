package com.smart.tutor.integration.dto;

import java.util.Map;

public record IntegrationRequest(
        String targetServiceId,
        String path,
        HttpMethodType method,
        Map<String, String> headers,
        Map<String, String> queryParams,
        Object body,
        String correlationId) {

    public IntegrationRequest {
        headers = headers == null ? Map.of() : Map.copyOf(headers);
        queryParams = queryParams == null ? Map.of() : Map.copyOf(queryParams);
    }

    public static IntegrationRequest of(String targetServiceId, String path, HttpMethodType method) {
        return new IntegrationRequest(targetServiceId, path, method, Map.of(), Map.of(), null, null);
    }
}
