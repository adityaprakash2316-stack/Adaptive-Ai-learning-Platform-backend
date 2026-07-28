package com.smart.tutor.pipeline.coordination;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class PipelineSynchronizationService {

    private final Map<String, ReentrantLock> locksByPipeline = new ConcurrentHashMap<>();

    public boolean tryLock(String pipelineId) {
        ReentrantLock lock = locksByPipeline.computeIfAbsent(pipelineId, key -> new ReentrantLock());
        return lock.tryLock();
    }

    public void unlock(String pipelineId) {
        ReentrantLock lock = locksByPipeline.get(pipelineId);
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
