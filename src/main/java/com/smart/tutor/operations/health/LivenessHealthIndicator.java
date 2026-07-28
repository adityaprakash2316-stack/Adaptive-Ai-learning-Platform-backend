package com.smart.tutor.operations.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class LivenessHealthIndicator implements HealthIndicator {

    private final DefaultLivenessCheck defaultLivenessCheck;

    public LivenessHealthIndicator(DefaultLivenessCheck defaultLivenessCheck) {
        this.defaultLivenessCheck = defaultLivenessCheck;
    }

    @Override
    public Health health() {
        return defaultLivenessCheck.isAlive() ? Health.up().build() : Health.down().build();
    }
}
