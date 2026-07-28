package com.smart.tutor.operations.monitoring;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.time.Instant;

@Component
public class ApplicationMonitor {

    public ApplicationStatus status() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        return new ApplicationStatus(
                runtimeMXBean.getName(),
                Instant.ofEpochMilli(runtimeMXBean.getStartTime()),
                runtimeMXBean.getUptime());
    }
}
