package com.smart.tutor.workflow.dashboard;

import com.smart.tutor.workflow.queue.BackgroundQueueStatus;

import java.time.Instant;
import java.util.Map;

public record JobDashboardResponse(
        BackgroundQueueStatus queueStatus,
        Map<String, String> jobLifecycleStates,
        Instant generatedAt) {
}
