package com.smart.tutor.operations.health;

import com.smart.tutor.integration.dto.HealthResponse;

public interface HealthContributor {

    String name();

    HealthResponse check();
}
