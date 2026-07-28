package com.smart.tutor.academicanalytics;

import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class LearningOutcomeAnalyticsService {

    private final GoalLearningPathService goalLearningPathService;

    public LearningOutcomeAnalyticsService(GoalLearningPathService goalLearningPathService) {
        this.goalLearningPathService = goalLearningPathService;
    }

    public LearningOutcomeInsight analyze(List<Long> studentIds) {
        Objects.requireNonNull(studentIds, "studentIds");
        if (studentIds.isEmpty()) {
            return LearningOutcomeInsight.empty();
        }

        List<LearningGoal> allGoals = studentIds.stream()
                .distinct()
                .map(goalLearningPathService::preview)
                .flatMap(result -> result.learningGoals().stream())
                .toList();

        long completed = allGoals.stream().filter(g -> g.status() == LearningGoalStatus.COMPLETED).count();
        long atRisk = allGoals.stream().filter(g -> g.status() == LearningGoalStatus.AT_RISK).count();
        double rate = allGoals.isEmpty() ? 0.0 : (double) completed / allGoals.size();

        return new LearningOutcomeInsight(studentIds.size(), allGoals.size(), completed, atRisk, rate);
    }
}
