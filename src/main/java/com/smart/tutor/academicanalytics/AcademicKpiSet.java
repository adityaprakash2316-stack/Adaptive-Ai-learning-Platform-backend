package com.smart.tutor.academicanalytics;

import java.util.List;
import java.util.Objects;

public record AcademicKpiSet(int studentCount, double averageMastery, double averageEngagement,
                              double averageAccuracy, double averageLearningVelocity, long atRiskCount,
                              double atRiskRate, long activeStudentCount, List<Long> atRiskStudentIds) {

    public AcademicKpiSet {
        atRiskStudentIds = atRiskStudentIds == null ? List.of() : List.copyOf(atRiskStudentIds);
        atRiskRate = Math.max(0.0, Math.min(1.0, atRiskRate));
    }

    public static AcademicKpiSet empty() {
        return new AcademicKpiSet(0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0, List.of());
    }
}
