package com.smart.tutor.operations.diagnostics;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;

@Component
public class DeadlockDetector {

    public List<String> detect() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long[] deadlockedIds = threadMXBean.findDeadlockedThreads();
        List<String> deadlocked = new ArrayList<>();
        if (deadlockedIds != null) {
            for (ThreadInfo threadInfo : threadMXBean.getThreadInfo(deadlockedIds)) {
                if (threadInfo != null) {
                    deadlocked.add(threadInfo.getThreadName());
                }
            }
        }
        return deadlocked;
    }
}
