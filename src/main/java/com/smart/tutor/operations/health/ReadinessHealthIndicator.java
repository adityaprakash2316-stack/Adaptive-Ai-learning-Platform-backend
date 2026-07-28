package com.smart.tutor.operations.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class ReadinessHealthIndicator implements HealthIndicator {

    private final DefaultReadinessCheck defaultReadinessCheck;

    public ReadinessHealthIndicator(DefaultReadinessCheck defaultReadinessCheck) {
        this.defaultReadinessCheck = defaultReadinessCheck;
    }

    @Override
    public Health health() {
        return defaultReadinessCheck.isReady() ? Health.up().build() : Health.down().build();
    }
}
