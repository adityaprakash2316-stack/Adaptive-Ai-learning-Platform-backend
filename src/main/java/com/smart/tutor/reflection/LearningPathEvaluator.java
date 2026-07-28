package com.smart.tutor.reflection;

import com.smart.tutor.learningpath.LearningGoalProgress;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class LearningPathEvaluator {

    public Result evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        List<LearningGoalProgress> progressTargets = context.learningPathResult().progressTargets();

        double averageProgressRatio = progressTargets.stream()
                .mapToDouble(this::progressRatio)
                .average()
                .orElse(0.0);

        long milestoneCount = context.learningPathResult().milestones().size();
        double milestoneBonus = milestoneCount > 0 ? Math.min(0.2, milestoneCount * 0.02) : 0.0;

        double effectiveness = Math.max(0.0, Math.min(1.0, averageProgressRatio + milestoneBonus));

        String notes = "Learning path " + context.learningPathResult().learningPathId()
                + " shows average progress ratio of " + String.format("%.3f", averageProgressRatio)
                + " across " + progressTargets.size() + " tracked goal(s).";

        return new Result(ReflectionScore.of(effectiveness), averageProgressRatio, notes);
    }

    private double progressRatio(LearningGoalProgress progress) {
        if (progress.targetPercentComplete() <= 0.0) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, progress.currentPercentComplete() / progress.targetPercentComplete()));
    }

    public record Result(ReflectionScore pathEffectiveness, double averageProgressRatio, String notes) {
        public Result {
            Objects.requireNonNull(pathEffectiveness, "pathEffectiveness");
            Objects.requireNonNull(notes, "notes");
        }
    }
}
