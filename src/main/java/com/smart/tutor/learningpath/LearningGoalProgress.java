package com.smart.tutor.learningpath;

import java.util.Objects;

public record LearningGoalProgress(String goalId, double targetPercentComplete, double currentPercentComplete,
                                    LearningGoalStatus status) {

    public LearningGoalProgress {
        Objects.requireNonNull(goalId, "goalId");
        Objects.requireNonNull(status, "status");
        targetPercentComplete = Math.max(0.0, Math.min(100.0, targetPercentComplete));
        currentPercentComplete = Math.max(0.0, Math.min(100.0, currentPercentComplete));
    }

    public static LearningGoalProgress of(String goalId, double targetPercentComplete,
                                           double currentPercentComplete, LearningGoalStatus status) {
        return new LearningGoalProgress(goalId, targetPercentComplete, currentPercentComplete, status);
    }
}
