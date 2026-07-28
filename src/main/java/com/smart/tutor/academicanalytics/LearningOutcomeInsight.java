package com.smart.tutor.academicanalytics;

import java.util.Objects;

public record LearningOutcomeInsight(int studentCount, long totalGoals, long completedGoals, long atRiskGoals,
                                      double goalCompletionRate) {

    public LearningOutcomeInsight {
        goalCompletionRate = Math.max(0.0, Math.min(1.0, goalCompletionRate));
    }

    public static LearningOutcomeInsight empty() {
        return new LearningOutcomeInsight(0, 0, 0, 0, 0.0);
    }
}
