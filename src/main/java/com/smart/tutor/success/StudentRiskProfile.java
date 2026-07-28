package com.smart.tutor.success;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record StudentRiskProfile(Long studentId, boolean atRisk, List<StudentRiskIndicator> indicators,
                                  LocalDateTime assessedAt) {

    public StudentRiskProfile {
        Objects.requireNonNull(studentId, "studentId");
        indicators = indicators == null ? List.of() : List.copyOf(indicators);
        Objects.requireNonNull(assessedAt, "assessedAt");
    }
}
