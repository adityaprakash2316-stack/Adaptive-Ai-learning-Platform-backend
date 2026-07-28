package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class LearningPathValidator {

    public LearningPath validate(LearningPath path) {
        Objects.requireNonNull(path, "path");
        if (path.steps().isEmpty()) {
            return path;
        }

        List<LearningPathStep> ordered = new ArrayList<>(path.steps());
        ordered.sort((a, b) -> Integer.compare(a.stepOrder(), b.stepOrder()));

        List<LearningPathStep> normalized = new ArrayList<>();
        int expectedOrder = 1;
        for (LearningPathStep step : ordered) {
            normalized.add(LearningPathStep.of(expectedOrder, step.conceptName(), step.prerequisiteSatisfied(),
                    step.stepStatus()));
            expectedOrder++;
        }

        return LearningPath.of(path.pathId(), path.goalId(), List.copyOf(normalized), path.estimatedCompletionDate());
    }

    public List<LearningPath> validateAll(List<LearningPath> paths) {
        Objects.requireNonNull(paths, "paths");
        List<LearningPath> validated = new ArrayList<>();
        for (LearningPath path : paths) {
            validated.add(validate(path));
        }
        return List.copyOf(validated);
    }
}
