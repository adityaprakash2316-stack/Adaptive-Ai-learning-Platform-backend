package com.smart.tutor.workflow.lifecycle;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class LifecycleTracker {

    private final Map<String, JobLifecycleState> currentStates = new ConcurrentHashMap<>();
    private final Map<String, List<LifecycleTransition>> transitionHistory = new ConcurrentHashMap<>();

    public void transition(String subjectId, JobLifecycleState toState) {
        JobLifecycleState fromState = currentStates.getOrDefault(subjectId, JobLifecycleState.CREATED);
        currentStates.put(subjectId, toState);
        transitionHistory.computeIfAbsent(subjectId, key -> new CopyOnWriteArrayList<>())
                .add(LifecycleTransition.of(subjectId, fromState, toState));
    }

    public JobLifecycleState currentState(String subjectId) {
        return currentStates.getOrDefault(subjectId, JobLifecycleState.CREATED);
    }

    public List<LifecycleTransition> history(String subjectId) {
        return transitionHistory.getOrDefault(subjectId, List.of());
    }
}
