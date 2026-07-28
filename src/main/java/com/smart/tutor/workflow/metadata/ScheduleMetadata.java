package com.smart.tutor.workflow.metadata;

public record ScheduleMetadata(
        String scheduleId,
        String scheduleName,
        String scheduleType,
        String expression) {
}
