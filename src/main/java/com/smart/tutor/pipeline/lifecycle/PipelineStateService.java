package com.smart.tutor.pipeline.lifecycle;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PipelineStateService {

    private final Map<String, PipelineLifecycleState> states = new ConcurrentHashMap<>();

    public void setState(String pipelineId, PipelineLifecycleState state) {
        states.put(pipelineId, state);
    }

    public PipelineLifecycleState getState(String pipelineId) {
        return states.getOrDefault(pipelineId, PipelineLifecycleState.REGISTERED);
    }
}
