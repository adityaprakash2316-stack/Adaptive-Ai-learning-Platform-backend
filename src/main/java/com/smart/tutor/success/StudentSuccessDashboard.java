package com.smart.tutor.success;

import com.smart.tutor.model.Intervention;

import java.util.List;
import java.util.Objects;

public record StudentSuccessDashboard(Long studentId, StudentSuccessScore score, StudentRiskProfile risk,
                                       List<Intervention> interventions) {

    public StudentSuccessDashboard {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(score, "score");
        Objects.requireNonNull(risk, "risk");
        interventions = interventions == null ? List.of() : List.copyOf(interventions);
    }
}
