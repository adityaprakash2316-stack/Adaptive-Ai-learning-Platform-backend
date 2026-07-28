package com.smart.tutor.data.analytics;

import com.smart.tutor.data.registry.RegistryManager;
import com.smart.tutor.data.registry.RegistryStatistics;
import org.springframework.stereotype.Component;

@Component
public class RegistryAnalytics {

    private final RegistryManager registryManager;

    public RegistryAnalytics(RegistryManager registryManager) {
        this.registryManager = registryManager;
    }

    public RegistryStatistics currentStatistics() {
        return registryManager.statistics();
    }
}
