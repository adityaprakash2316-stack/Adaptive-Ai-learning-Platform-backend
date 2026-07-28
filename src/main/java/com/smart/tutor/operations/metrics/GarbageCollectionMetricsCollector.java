package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

@Component
public class GarbageCollectionMetricsCollector {

    public GarbageCollectionMetricsSnapshot collect() {
        long totalCollections = 0L;
        long totalCollectionTimeMs = 0L;
        for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long count = bean.getCollectionCount();
            long time = bean.getCollectionTime();
            totalCollections += Math.max(count, 0L);
            totalCollectionTimeMs += Math.max(time, 0L);
        }
        return new GarbageCollectionMetricsSnapshot(totalCollections, totalCollectionTimeMs);
    }
}
