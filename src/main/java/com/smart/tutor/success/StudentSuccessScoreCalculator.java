package com.smart.tutor.success;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.AnalyticsHistoryService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import com.smart.tutor.model.AnalyticsHistory;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class StudentSuccessScoreCalculator {

    private final LearningAnalyticsService learningAnalyticsService;
    private final AnalyticsHistoryService analyticsHistoryService;
    private final GoalLearningPathService goalLearningPathService;
    private final StudentConceptMasteryRepository studentConceptMasteryRepository;

    public StudentSuccessScoreCalculator(LearningAnalyticsService learningAnalyticsService,
                                          AnalyticsHistoryService analyticsHistoryService,
                                          GoalLearningPathService goalLearningPathService,
                                          StudentConceptMasteryRepository studentConceptMasteryRepository) {
        this.learningAnalyticsService = learningAnalyticsService;
        this.analyticsHistoryService = analyticsHistoryService;
        this.goalLearningPathService = goalLearningPathService;
        this.studentConceptMasteryRepository = studentConceptMasteryRepository;
    }

    public StudentSuccessScore compute(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");

        LearningAnalyticsReport analytics = learningAnalyticsService.preview(studentId);
        double academicSuccess = analytics.masteryStatistics().value();
        double engagement = analytics.engagementStatistics().value();
        double learningProgress = analytics.learningVelocity().value();
        double consistency = analytics.accuracyStatistics().value();

        List<LearningGoal> goals = goalLearningPathService.preview(studentId).learningGoals();
        double completion = goals.isEmpty() ? 0.5
                : (double) goals.stream().filter(g -> g.status() == LearningGoalStatus.COMPLETED).count() / goals.size();

        double knowledgeGrowth = computeKnowledgeGrowth(studentId, academicSuccess);
        double skillMastery = computeSkillMastery(studentId, academicSuccess);

        double overall = (academicSuccess * 0.2) + (learningProgress * 0.15) + (engagement * 0.15)
                + (consistency * 0.15) + (completion * 0.15) + (knowledgeGrowth * 0.1) + (skillMastery * 0.1);

        return new StudentSuccessScore(academicSuccess, learningProgress, engagement, consistency, completion,
                knowledgeGrowth, skillMastery, overall, LocalDateTime.now());
    }

    private double computeKnowledgeGrowth(Long studentId, double currentMastery) {
        List<AnalyticsHistory> snapshots = analyticsHistoryService.forStudent(studentId).stream()
                .sorted(Comparator.comparing(this::timestampOf))
                .toList();
        if (snapshots.isEmpty()) {
            return currentMastery;
        }
        double baseline = snapshots.get(0).getMasteryScore();
        double growth = 0.5 + (currentMastery - baseline);
        return Math.max(0.0, Math.min(1.0, growth));
    }

    private double computeSkillMastery(Long studentId, double fallback) {
        List<StudentConceptMastery> masteries = studentConceptMasteryRepository.findByStudentId(studentId);
        return masteries.stream()
                .map(StudentConceptMastery::getMasteryScore)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(fallback);
    }

    private LocalDateTime timestampOf(AnalyticsHistory h) {
        return h.getGeneratedAt() != null ? h.getGeneratedAt() : h.getCreatedAt();
    }
}
