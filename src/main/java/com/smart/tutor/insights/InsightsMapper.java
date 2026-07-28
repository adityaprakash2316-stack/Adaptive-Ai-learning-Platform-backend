package com.smart.tutor.insights;

import com.smart.tutor.insights.dto.PersonalizedLearningReportResponse;
import com.smart.tutor.insights.dto.TeacherInsightDashboardResponse;
import org.springframework.stereotype.Component;

@Component
public class InsightsMapper {

    public PersonalizedLearningReportResponse toResponse(PersonalizedLearningReport report) {
        return new PersonalizedLearningReportResponse(
                report.insightId(), report.studentId(), report.progress().headline(),
                report.progress().mastery().value(), report.progress().engagement().value(),
                report.progress().accuracy().value(), report.progress().learningVelocity().value(),
                report.weakTopics(), report.strongTopics(), report.conceptMastery(),
                report.trends().narrative(), report.trends().trends(), report.timeBasedPerformance(),
                report.goalAchievement(), report.skillGrowth(), report.personalizationSummary(),
                report.recommendedNextTopics(), report.actionableInsights(), report.generatedAt());
    }

    public TeacherInsightDashboardResponse toResponse(TeacherInsightDashboard dashboard) {
        return new TeacherInsightDashboardResponse(
                dashboard.studentCount(), dashboard.averageMastery(), dashboard.averageEngagement(),
                dashboard.averageAccuracy(), dashboard.atRiskStudents(), dashboard.topPerformers(),
                dashboard.allStudents(), dashboard.generatedAt());
    }
}
