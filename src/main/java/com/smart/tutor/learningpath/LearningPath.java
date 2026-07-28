package com.smart.tutor.learningpath;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record LearningPath(String pathId, String goalId, List<LearningPathStep> steps,
                            LocalDate estimatedCompletionDate) {

    public LearningPath {
        Objects.requireNonNull(pathId, "pathId");
        Objects.requireNonNull(goalId, "goalId");
        Objects.requireNonNull(estimatedCompletionDate, "estimatedCompletionDate");
        steps = steps == null ? List.of() : List.copyOf(steps);
    }

    public static LearningPath of(String pathId, String goalId, List<LearningPathStep> steps,
                                   LocalDate estimatedCompletionDate) {
        return new LearningPath(pathId, goalId, steps, estimatedCompletionDate);
    }
}
