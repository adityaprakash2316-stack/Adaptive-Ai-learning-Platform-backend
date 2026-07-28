package com.smart.tutor.integration.monitoring;

import com.smart.tutor.integration.dto.ServiceInfoResponse;

import java.time.Instant;
import java.util.List;

public record ServiceStatusDashboardResponse(
        List<ServiceInfoResponse> services,
        long healthyCount,
        long unhealthyCount,
        Instant generatedAt) {
}
