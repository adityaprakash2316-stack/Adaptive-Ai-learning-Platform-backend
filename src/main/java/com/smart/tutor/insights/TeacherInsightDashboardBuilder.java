package com.smart.tutor.insights;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class TeacherInsightDashboardBuilder {

    private static final int AT_RISK_LIMIT = 10;
    private static final int TOP_PERFORMER_LIMIT = 10;
    private static final double AT_RISK_MASTERY_THRESHOLD = 0.5;

    public TeacherInsightDashboard build(List<PersonalizedLearningReport> reports, Map<Long, String> studentNames) {
        Objects.requireNonNull(reports, "reports");

        List<TeacherInsightDashboard.StudentInsightSummary> summaries = reports.stream()
                .map(r -> new TeacherInsightDashboard.StudentInsightSummary(
                        r.studentId(),
                        studentNames.getOrDefault(r.studentId(), "Student #" + r.studentId()),
                        r.progress().mastery().value(),
                        r.progress().engagement().value(),
                        r.weakTopics().size(),
                        r.goalAchievement().atRiskGoals()))
                .toList();

        double avgMastery = summaries.stream().mapToDouble(TeacherInsightDashboard.StudentInsightSummary::masteryScore).average().orElse(0.0);
        double avgEngagement = summaries.stream().mapToDouble(TeacherInsightDashboard.StudentInsightSummary::engagementScore).average().orElse(0.0);
        double avgAccuracy = reports.stream().mapToDouble(r -> r.progress().accuracy().value()).average().orElse(0.0);

        List<TeacherInsightDashboard.StudentInsightSummary> atRisk = summaries.stream()
                .filter(s -> s.masteryScore() < AT_RISK_MASTERY_THRESHOLD || s.atRiskGoalCount() > 0)
                .sorted(Comparator.comparingDouble(TeacherInsightDashboard.StudentInsightSummary::masteryScore))
                .limit(AT_RISK_LIMIT)
                .toList();

        List<TeacherInsightDashboard.StudentInsightSummary> topPerformers = summaries.stream()
                .sorted(Comparator.comparingDouble(TeacherInsightDashboard.StudentInsightSummary::masteryScore).reversed())
                .limit(TOP_PERFORMER_LIMIT)
                .toList();

        return new TeacherInsightDashboard(summaries.size(), avgMastery, avgEngagement, avgAccuracy, atRisk,
                topPerformers, summaries, LocalDateTime.now());
    }
}
