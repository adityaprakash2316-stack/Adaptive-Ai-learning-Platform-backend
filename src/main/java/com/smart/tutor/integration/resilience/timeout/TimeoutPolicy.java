package com.smart.tutor.integration.resilience.timeout;

import java.time.Duration;

public record TimeoutPolicy(Duration timeout) {

    public static TimeoutPolicy of(Duration timeout) {
        return new TimeoutPolicy(timeout);
    }
}
