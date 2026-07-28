package com.smart.tutor.insights;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record TeacherInsightDashboard(int studentCount, double averageMastery, double averageEngagement,
                                       double averageAccuracy, List<StudentInsightSummary> atRiskStudents,
                                       List<StudentInsightSummary> topPerformers,
                                       List<StudentInsightSummary> allStudents, LocalDateTime generatedAt) {

    public TeacherInsightDashboard {
        atRiskStudents = atRiskStudents == null ? List.of() : List.copyOf(atRiskStudents);
        topPerformers = topPerformers == null ? List.of() : List.copyOf(topPerformers);
        allStudents = allStudents == null ? List.of() : List.copyOf(allStudents);
        Objects.requireNonNull(generatedAt, "generatedAt");
    }

    public record StudentInsightSummary(Long studentId, String studentName, double masteryScore,
                                         double engagementScore, long weakTopicCount, long atRiskGoalCount) {

        public StudentInsightSummary {
            Objects.requireNonNull(studentId, "studentId");
        }
    }
}
