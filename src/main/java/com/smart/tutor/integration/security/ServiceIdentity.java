package com.smart.tutor.integration.security;

public record ServiceIdentity(
        String serviceId,
        String apiKeyHeaderName) {

    public static ServiceIdentity of(String serviceId) {
        return new ServiceIdentity(serviceId, "X-Api-Key");
    }
}
