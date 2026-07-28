package com.smart.tutor.workflow.scheduler;

import java.time.LocalTime;
import java.util.List;

public record ExecutionCalendarPlaceholder(
        List<LocalTime> blackoutWindows) {

    public static ExecutionCalendarPlaceholder empty() {
        return new ExecutionCalendarPlaceholder(List.of());
    }
}
