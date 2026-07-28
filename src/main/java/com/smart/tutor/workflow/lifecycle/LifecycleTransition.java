package com.smart.tutor.workflow.lifecycle;

import java.time.Instant;

public record LifecycleTransition(
        String subjectId,
        JobLifecycleState fromState,
        JobLifecycleState toState,
        Instant transitionedAt) {

    public static LifecycleTransition of(String subjectId, JobLifecycleState fromState, JobLifecycleState toState) {
        return new LifecycleTransition(subjectId, fromState, toState, Instant.now());
    }
}
