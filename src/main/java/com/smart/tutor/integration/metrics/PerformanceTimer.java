package com.smart.tutor.integration.metrics;

public final class PerformanceTimer {

    private final long startNanos;

    private PerformanceTimer(long startNanos) {
        this.startNanos = startNanos;
    }

    public static PerformanceTimer start() {
        return new PerformanceTimer(System.nanoTime());
    }

    public long elapsedMillis() {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
