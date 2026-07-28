package com.smart.tutor.operations.monitoring;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ComponentMonitor {

    private final Map<String, ComponentStatus> components = new ConcurrentHashMap<>();

    public void report(String componentName, String status) {
        components.put(componentName, new ComponentStatus(componentName, status, Instant.now()));
    }

    public Map<String, ComponentStatus> snapshot() {
        return Map.copyOf(components);
    }
}
