package com.smart.tutor.operations.health;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class DefaultLivenessCheck implements LivenessCheck {

    private final AtomicBoolean alive = new AtomicBoolean(true);

    @Override
    public boolean isAlive() {
        return alive.get();
    }

    public void markUnhealthy() {
        alive.set(false);
    }
}
