package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

@Component
public class ThreadMetricsCollector {

    public ThreadMetricsSnapshot collect() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        return new ThreadMetricsSnapshot(
                threadMXBean.getThreadCount(),
                threadMXBean.getPeakThreadCount(),
                threadMXBean.getDaemonThreadCount());
    }
}
