package com.smart.tutor.frontend.dto.teacher;

import java.util.List;

public record TeacherOverviewDTO(List<String> mostFailedConcepts, List<String> mostCommonMisconceptions,
                                  int atRiskStudentCount, Double averageMasteryAcrossStudents,
                                  Double averageHintUsage, String aiRecommendations) {

    public TeacherOverviewDTO {
        mostFailedConcepts = mostFailedConcepts == null ? List.of() : List.copyOf(mostFailedConcepts);
        mostCommonMisconceptions = mostCommonMisconceptions == null ? List.of() : List.copyOf(mostCommonMisconceptions);
    }
}
