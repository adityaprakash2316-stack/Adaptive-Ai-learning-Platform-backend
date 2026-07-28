package com.smart.tutor.success;

import java.util.Objects;

public record StudentRiskIndicator(String category, RiskSeverity severity, String description) {

    public StudentRiskIndicator {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(description, "description");
    }
}
