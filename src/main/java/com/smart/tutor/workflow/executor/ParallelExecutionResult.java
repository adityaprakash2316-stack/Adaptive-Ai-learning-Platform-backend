package com.smart.tutor.workflow.executor;

import java.util.List;

public record ParallelExecutionResult<T>(List<AsyncResult<T>> results, boolean allSucceeded,
                                          int succeededCount, int failedCount, boolean timedOut) {

    @SuppressWarnings("unchecked")
    public static <T> ParallelExecutionResult<T> from(List<AsyncResult<?>> rawResults, boolean timedOut) {
        List<AsyncResult<T>> results = rawResults.stream().map(r -> (AsyncResult<T>) r).toList();
        long succeeded = results.stream().filter(r -> r.completed() && r.success()).count();
        long failed = results.stream().filter(r -> r.completed() && !r.success()).count();
        boolean allSucceeded = !timedOut && succeeded == results.size();
        return new ParallelExecutionResult<>(results, allSucceeded, (int) succeeded, (int) failed, timedOut);
    }
}
