package com.smart.tutor.operations.monitoring;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

@Component
public class ThreadMonitor {

    public boolean hasDeadlockedThreads() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long[] deadlocked = threadMXBean.findDeadlockedThreads();
        return deadlocked != null && deadlocked.length > 0;
    }
}
