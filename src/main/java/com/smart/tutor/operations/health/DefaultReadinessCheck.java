package com.smart.tutor.operations.health;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class DefaultReadinessCheck implements ReadinessCheck {

    private final AtomicBoolean ready = new AtomicBoolean(false);

    @Override
    public boolean isReady() {
        return ready.get();
    }

    public void markReady() {
        ready.set(true);
    }

    public void markNotReady() {
        ready.set(false);
    }
}
