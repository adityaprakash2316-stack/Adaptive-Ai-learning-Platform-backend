package com.smart.tutor.integration.dto;

import java.util.Set;

public record ServiceInfoResponse(
        String serviceId,
        String displayName,
        String baseUrl,
        boolean healthy,
        Set<String> tags) {
}
