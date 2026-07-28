package com.smart.tutor.operations.diagnostics;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

@Component
public class ThreadDumpService {

    public String captureDump() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        StringBuilder builder = new StringBuilder();
        for (ThreadInfo threadInfo : threadMXBean.dumpAllThreads(false, false)) {
            builder.append(threadInfo.toString());
        }
        return builder.toString();
    }
}
