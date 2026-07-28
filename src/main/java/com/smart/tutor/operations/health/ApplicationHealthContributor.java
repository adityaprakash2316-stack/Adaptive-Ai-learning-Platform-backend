package com.smart.tutor.operations.health;

import com.smart.tutor.integration.dto.HealthResponse;
import org.springframework.stereotype.Component;

@Component
public class ApplicationHealthContributor implements HealthContributor {

    @Override
    public String name() {
        return "application";
    }

    @Override
    public HealthResponse check() {
        return HealthResponse.up("state", "running");
    }
}
