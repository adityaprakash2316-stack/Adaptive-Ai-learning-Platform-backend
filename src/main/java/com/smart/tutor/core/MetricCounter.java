package com.smart.tutor.core;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

public final class MetricCounter {

    private final LongAdder count = new LongAdder();
    private final DoubleAdder sum = new DoubleAdder();

    public void record(double value) {
        count.increment();
        sum.add(value);
    }

    public long count() {
        return count.sum();
    }

    public double sum() {
        return sum.sum();
    }

    public double average() {
        long total = count.sum();
        return total == 0 ? 0.0 : sum.sum() / total;
    }
}
