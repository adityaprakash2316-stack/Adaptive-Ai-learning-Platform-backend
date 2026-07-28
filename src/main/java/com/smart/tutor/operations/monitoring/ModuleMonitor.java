package com.smart.tutor.operations.monitoring;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ModuleMonitor {

    private final Map<String, ModuleStatus> modules = new ConcurrentHashMap<>();

    public void reportStatus(ModuleStatus moduleStatus) {
        modules.put(moduleStatus.moduleName(), moduleStatus);
    }

    public Map<String, ModuleStatus> allModules() {
        return Map.copyOf(modules);
    }
}
