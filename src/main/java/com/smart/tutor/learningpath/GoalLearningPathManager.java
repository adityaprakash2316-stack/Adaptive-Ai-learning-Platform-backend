package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class GoalLearningPathManager {

    private final GoalLearningPathAnalyzer analyzer;

    public GoalLearningPathManager(GoalLearningPathAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public GoalRecommendation process(LearningPathContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
