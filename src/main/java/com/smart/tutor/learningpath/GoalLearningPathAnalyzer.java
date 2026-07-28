package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class GoalLearningPathAnalyzer {

    private final LearningGoalPlanner goalPlanner;
    private final MilestonePlanner milestonePlanner;
    private final ProgressTracker progressTracker;
    private final LearningPathValidator validator;

    public GoalLearningPathAnalyzer(LearningGoalPlanner goalPlanner, MilestonePlanner milestonePlanner,
                                     ProgressTracker progressTracker, LearningPathValidator validator) {
        this.goalPlanner = goalPlanner;
        this.milestonePlanner = milestonePlanner;
        this.progressTracker = progressTracker;
        this.validator = validator;
    }

    public GoalRecommendation analyze(LearningPathContext context) {
        Objects.requireNonNull(context, "context");

        List<LearningGoal> goals = goalPlanner.plan(context);

        List<LearningMilestone> milestones = new ArrayList<>();
        List<LearningPath> paths = new ArrayList<>();
        for (LearningGoal goal : goals) {
            milestones.addAll(milestonePlanner.plan(goal));
            paths.add(buildPath(goal, context));
        }

        List<LearningPath> validatedPaths = validator.validateAll(paths);
        LearningRoadmap roadmap = buildRoadmap(context, goals, validatedPaths);
        List<LearningGoalProgress> progressTargets = progressTracker.track(goals, context);
        List<String> priorityOrder = buildPriorityOrder(goals);
        LocalDate expectedCompletionDate = goals.stream()
                .map(LearningGoal::targetDate)
                .max(LocalDate::compareTo)
                .orElse(LocalDate.now());
        String explanation = buildExplanation(context, goals);

        return GoalRecommendation.of(goals, roadmap, milestones, progressTargets, priorityOrder,
                expectedCompletionDate, explanation);
    }

    private LearningPath buildPath(LearningGoal goal, LearningPathContext context) {
        List<LearningPathStep> steps = new ArrayList<>();
        int order = 1;
        for (String concept : goal.targetConcepts()) {
            boolean prerequisiteSatisfied = !context.weakConcepts().contains(concept)
                    && !context.gapMissingConceptNames().contains(concept);
            String status = context.strongConcepts().contains(concept) ? "MASTERED" : "PENDING";
            steps.add(LearningPathStep.of(order, concept, prerequisiteSatisfied, status));
            order++;
        }
        return LearningPath.of(goal.goalId() + "-path", goal.goalId(), steps, goal.targetDate());
    }

    private LearningRoadmap buildRoadmap(LearningPathContext context, List<LearningGoal> goals,
                                          List<LearningPath> paths) {
        Map<LearningGoalType, List<LearningGoal>> byType = new LinkedHashMap<>();
        for (LearningGoalType type : LearningGoalType.values()) {
            byType.put(type, new ArrayList<>());
        }
        goals.forEach(goal -> byType.get(goal.type()).add(goal));

        List<RoadmapStage> stages = new ArrayList<>();
        int stageOrder = 1;
        for (LearningGoalType type : LearningGoalType.values()) {
            List<LearningGoal> typeGoals = byType.get(type);
            if (typeGoals.isEmpty()) {
                continue;
            }
            List<String> concepts = new ArrayList<>();
            typeGoals.forEach(goal -> concepts.addAll(goal.targetConcepts()));

            List<LearningPath> stagePaths = paths.stream()
                    .filter(path -> typeGoals.stream().anyMatch(goal -> goal.goalId().equals(path.goalId())))
                    .toList();

            LocalDate startDate = LocalDate.now();
            LocalDate endDate = typeGoals.stream()
                    .map(LearningGoal::targetDate)
                    .max(LocalDate::compareTo)
                    .orElse(startDate);

            stages.add(RoadmapStage.of(stageOrder, type.name(), List.copyOf(concepts), stagePaths, startDate,
                    endDate));
            stageOrder++;
        }

        String headline = "Learning roadmap for student " + context.studentId() + " spans " + stages.size()
                + " stages across " + goals.size() + " goals.";
        List<String> highlights = new ArrayList<>();
        stages.forEach(stage -> highlights.add(stage.stageName() + ": " + stage.concepts().size() + " concepts"));

        RoadmapSummary summary = RoadmapSummary.of(headline, highlights);
        return LearningRoadmap.of("roadmap-" + context.studentId() + "-" + System.currentTimeMillis(),
                context.studentId(), List.copyOf(stages), summary);
    }

    private List<String> buildPriorityOrder(List<LearningGoal> goals) {
        return goals.stream()
                .sorted(Comparator.comparingInt((LearningGoal goal) -> priorityRank(goal.priority())).reversed()
                        .thenComparing(LearningGoal::targetDate))
                .map(LearningGoal::goalId)
                .toList();
    }

    private int priorityRank(LearningGoalPriority priority) {
        return switch (priority) {
            case CRITICAL -> 4;
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }

    private String buildExplanation(LearningPathContext context, List<LearningGoal> goals) {
        return "Learning path for student " + context.studentId() + " generated " + goals.size()
                + " goals based on mastery band " + context.analyticsMasteryBand() + ", gap severity "
                + context.gapSeverityBand() + ", recommendation priority " + context.recommendationPriority()
                + ", and difficulty level " + context.difficultyRecommendedLevel() + ".";
    }
}
