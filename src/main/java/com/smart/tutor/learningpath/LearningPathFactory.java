package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class LearningPathFactory {

    public LearningPathResult build(Long studentId, LearningPathContext context, GoalRecommendation recommendation) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(recommendation, "recommendation");

        String learningPathId = "learning-path-" + studentId + "-" + System.currentTimeMillis();
        LearningPathSummary summary = buildSummary(context, recommendation);

        return LearningPathResult.of(learningPathId, studentId, recommendation.goals(), recommendation.roadmap(),
                recommendation.milestones(), recommendation.progressTargets(), recommendation.priorityOrder(),
                recommendation.expectedCompletionDate(), summary);
    }

    private LearningPathSummary buildSummary(LearningPathContext context, GoalRecommendation recommendation) {
        String headline = "Learning path for student " + context.studentId() + " covers "
                + recommendation.goals().size() + " goals and " + recommendation.milestones().size()
                + " milestones, targeting completion by " + recommendation.expectedCompletionDate() + ".";

        List<String> highlights = new ArrayList<>();
        recommendation.goals().forEach(goal -> highlights.add(goal.type() + ": " + goal.title() + " ("
                + goal.priority() + ")"));
        highlights.add(recommendation.explanation());

        return LearningPathSummary.of(headline, highlights);
    }
}
