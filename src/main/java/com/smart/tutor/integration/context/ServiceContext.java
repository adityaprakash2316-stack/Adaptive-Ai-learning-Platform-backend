package com.smart.tutor.integration.context;

public record ServiceContext(
        String serviceId,
        String environment,
        String version) {
}
