package com.smart.tutor.operations.performance;

public final class ExecutionTimer {

    private final long startNanos;

    private ExecutionTimer(long startNanos) {
        this.startNanos = startNanos;
    }

    public static ExecutionTimer start() {
        return new ExecutionTimer(System.nanoTime());
    }

    public long elapsedMillis() {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
