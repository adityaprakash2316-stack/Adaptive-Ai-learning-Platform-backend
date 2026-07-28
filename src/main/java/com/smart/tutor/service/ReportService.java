package com.smart.tutor.service;

import com.smart.tutor.dto.ProgressReportResponse;
import com.smart.tutor.dto.ReportNarrative;
import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.event.ReportGeneratedEvent;
import com.smart.tutor.event.TutoringEventPublisher;
import com.smart.tutor.service.agent.ReportAgentInput;
import com.smart.tutor.service.agent.ReportGeneratorAgent;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final AnalyticsService analyticsService;
    private final ReportGeneratorAgent reportGeneratorAgent;
    private final AgentOrchestrator agentOrchestrator;
    private final TutoringEventPublisher eventPublisher;

    public ReportService(AnalyticsService analyticsService, ReportGeneratorAgent reportGeneratorAgent,
                          AgentOrchestrator agentOrchestrator, TutoringEventPublisher eventPublisher) {
        this.analyticsService = analyticsService;
        this.reportGeneratorAgent = reportGeneratorAgent;
        this.agentOrchestrator = agentOrchestrator;
        this.eventPublisher = eventPublisher;
    }

    public ProgressReportResponse generate(Long studentId, String periodType) {
        StudentDashboardResponse dashboard = analyticsService.buildStudentDashboard(studentId, periodType);
        ReportAgentInput input = new ReportAgentInput(periodType, dashboard);
        AgentExecutionContext ctx = AgentExecutionContext.forStudent(studentId);

        ReportNarrative narrative = agentOrchestrator.execute(
                "ReportGeneratorAgent", reportGeneratorAgent, input, ctx,
                r -> periodType + " report for student " + studentId,
                () -> {
                    ReportNarrative fb = new ReportNarrative();
                    fb.setRecommendedTopics(dashboard.getWeakTopics());
                    fb.setStudyPlan("Focus on the listed weak topics with short, daily practice sessions.");
                    fb.setPredictedImprovement("Consistent practice on weak topics should raise mastery noticeably within the next period.");
                    fb.setConfidence(0.0);
                    return fb;
                });

        ProgressReportResponse report = new ProgressReportResponse();
        report.setPeriodType(periodType);
        report.setOverallMasteryPercent(dashboard.getOverallMasteryPercent());
        report.setStrengths(dashboard.getStrongTopics());
        report.setWeaknesses(dashboard.getWeakTopics());
        report.setLearningStreakDays(dashboard.getLearningStreakDays());
        report.setTimeSpentMinutes(dashboard.getTotalTimeSpentMinutes());
        report.setRecommendedTopics(narrative.getRecommendedTopics());
        report.setStudyPlan(narrative.getStudyPlan());
        report.setPredictedImprovement(narrative.getPredictedImprovement());

        eventPublisher.publishReportGenerated(new ReportGeneratedEvent(
                studentId, periodType, dashboard.getOverallMasteryPercent(), LocalDateTime.now()));

        return report;
    }
}
