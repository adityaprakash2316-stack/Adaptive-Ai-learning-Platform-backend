package com.smart.tutor.insights.dto;

import com.smart.tutor.insights.TeacherInsightDashboard;

import java.time.LocalDateTime;
import java.util.List;

public record TeacherInsightDashboardResponse(
        int studentCount,
        double averageMastery,
        double averageEngagement,
        double averageAccuracy,
        List<TeacherInsightDashboard.StudentInsightSummary> atRiskStudents,
        List<TeacherInsightDashboard.StudentInsightSummary> topPerformers,
        List<TeacherInsightDashboard.StudentInsightSummary> allStudents,
        LocalDateTime generatedAt) {
}
