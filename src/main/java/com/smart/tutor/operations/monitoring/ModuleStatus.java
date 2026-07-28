package com.smart.tutor.operations.monitoring;

public record ModuleStatus(
        String moduleName,
        String status,
        String details) {
}
