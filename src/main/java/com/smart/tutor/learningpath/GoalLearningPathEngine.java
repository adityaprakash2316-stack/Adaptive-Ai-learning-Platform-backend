package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class GoalLearningPathEngine {

    private final GoalLearningPathManager manager;

    public GoalLearningPathEngine(GoalLearningPathManager manager) {
        this.manager = manager;
    }

    public GoalRecommendation plan(LearningPathContext context) {
        Objects.requireNonNull(context, "context");
        return manager.process(context);
    }
}
