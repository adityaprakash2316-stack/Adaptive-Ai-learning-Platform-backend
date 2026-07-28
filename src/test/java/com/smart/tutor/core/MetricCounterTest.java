package com.smart.tutor.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class MetricCounterTest {

    @Test
    void averageIsZeroBeforeAnyRecordCall() {
        MetricCounter counter = new MetricCounter();

        assertThat(counter.count()).isZero();
        assertThat(counter.average()).isZero();
    }

    @Test
    void recordAccumulatesCountSumAndAverage() {
        MetricCounter counter = new MetricCounter();

        counter.record(0.4);
        counter.record(0.8);

        assertThat(counter.count()).isEqualTo(2);
        assertThat(counter.sum()).isCloseTo(1.2, within(0.0001));
        assertThat(counter.average()).isCloseTo(0.6, within(0.0001));
    }
}
