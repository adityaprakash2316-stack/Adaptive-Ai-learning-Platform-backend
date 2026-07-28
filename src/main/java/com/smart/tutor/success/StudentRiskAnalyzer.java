package com.smart.tutor.success;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class StudentRiskAnalyzer {

    private static final double LOW_MASTERY_THRESHOLD = 0.4;
    private static final double LOW_ENGAGEMENT_THRESHOLD = 0.4;
    private static final int WEAK_TOPIC_COUNT_THRESHOLD = 3;
    private static final double WEAK_TOPIC_SCORE_THRESHOLD = 0.5;

    private final LearningAnalyticsService learningAnalyticsService;
    private final GoalLearningPathService goalLearningPathService;
    private final StudentConceptMasteryRepository studentConceptMasteryRepository;

    public StudentRiskAnalyzer(LearningAnalyticsService learningAnalyticsService,
                                GoalLearningPathService goalLearningPathService,
                                StudentConceptMasteryRepository studentConceptMasteryRepository) {
        this.learningAnalyticsService = learningAnalyticsService;
        this.goalLearningPathService = goalLearningPathService;
        this.studentConceptMasteryRepository = studentConceptMasteryRepository;
    }

    public StudentRiskProfile analyze(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        List<StudentRiskIndicator> indicators = new ArrayList<>();

        LearningAnalyticsReport analytics = learningAnalyticsService.preview(studentId);
        double mastery = analytics.masteryStatistics().value();
        double engagement = analytics.engagementStatistics().value();

        if (mastery < LOW_MASTERY_THRESHOLD) {
            RiskSeverity severity = mastery < 0.2 ? RiskSeverity.CRITICAL : RiskSeverity.HIGH;
            indicators.add(new StudentRiskIndicator("ACADEMIC_PERFORMANCE", severity,
                    "Overall mastery is " + Math.round(mastery * 100) + "%, below the expected threshold."));
        }

        if (engagement < LOW_ENGAGEMENT_THRESHOLD) {
            indicators.add(new StudentRiskIndicator("ENGAGEMENT", RiskSeverity.MEDIUM,
                    "Engagement is " + Math.round(engagement * 100) + "%, lower than typical."));
        }

        boolean masteryDeclining = analytics.trendAnalysis().stream()
                .anyMatch(t -> t.metricName().equals("mastery") && t.direction() == LearningAnalyticsTrend.Direction.DECLINING);
        if (masteryDeclining) {
            indicators.add(new StudentRiskIndicator("DECLINING_TREND", RiskSeverity.HIGH,
                    "Mastery has been declining over recent sessions."));
        }

        long weakTopicCount = studentConceptMasteryRepository.findByStudentId(studentId).stream()
                .filter(m -> m.getAttempts() != null && m.getAttempts() > 0)
                .filter(m -> m.getMasteryScore() != null && m.getMasteryScore() < WEAK_TOPIC_SCORE_THRESHOLD)
                .count();
        if (weakTopicCount >= WEAK_TOPIC_COUNT_THRESHOLD) {
            indicators.add(new StudentRiskIndicator("KNOWLEDGE_GAPS", RiskSeverity.MEDIUM,
                    weakTopicCount + " concepts are below a passing mastery level."));
        }

        List<LearningGoal> goals = goalLearningPathService.preview(studentId).learningGoals();
        long atRiskGoals = goals.stream().filter(g -> g.status() == LearningGoalStatus.AT_RISK).count();
        if (atRiskGoals > 0) {
            indicators.add(new StudentRiskIndicator("GOAL_PROGRESS", RiskSeverity.MEDIUM,
                    atRiskGoals + " learning goal(s) are at risk of being missed."));
        }

        boolean atRisk = indicators.stream()
                .anyMatch(i -> i.severity() == RiskSeverity.HIGH || i.severity() == RiskSeverity.CRITICAL)
                || indicators.size() >= 2;

        return new StudentRiskProfile(studentId, atRisk, indicators, LocalDateTime.now());
    }
}
