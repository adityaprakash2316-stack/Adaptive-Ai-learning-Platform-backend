package com.smart.tutor.controller;

import com.smart.tutor.insights.ActionableInsight;
import com.smart.tutor.insights.ConceptMasteryAnalyzer;
import com.smart.tutor.insights.GoalAchievementAnalyzer;
import com.smart.tutor.insights.GoalAchievementInsight;
import com.smart.tutor.insights.InsightsAuditService;
import com.smart.tutor.insights.InsightsHistoryService;
import com.smart.tutor.insights.InsightsMapper;
import com.smart.tutor.insights.InsightsMetrics;
import com.smart.tutor.insights.InsightsService;
import com.smart.tutor.insights.LearningTrendAnalyzer;
import com.smart.tutor.insights.LearningTrendInsight;
import com.smart.tutor.insights.PersonalizedLearningReport;
import com.smart.tutor.insights.SkillGrowthInsight;
import com.smart.tutor.insights.SkillGrowthTracker;
import com.smart.tutor.insights.StrongTopicAnalyzer;
import com.smart.tutor.insights.TimeBasedPerformanceAnalyzer;
import com.smart.tutor.insights.TimeWindowPerformance;
import com.smart.tutor.insights.TopicInsight;
import com.smart.tutor.insights.WeakTopicAnalyzer;
import com.smart.tutor.insights.dto.PersonalizedLearningReportResponse;
import com.smart.tutor.insights.dto.TeacherInsightDashboardResponse;
import com.smart.tutor.insights.export.InsightExportService;
import com.smart.tutor.model.InsightAudit;
import com.smart.tutor.model.InsightHistory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/learning-insights")
public class LearningInsightsController {

    private final InsightsService insightsService;
    private final InsightsMapper mapper;
    private final WeakTopicAnalyzer weakTopicAnalyzer;
    private final StrongTopicAnalyzer strongTopicAnalyzer;
    private final ConceptMasteryAnalyzer conceptMasteryAnalyzer;
    private final LearningTrendAnalyzer learningTrendAnalyzer;
    private final TimeBasedPerformanceAnalyzer timeBasedPerformanceAnalyzer;
    private final GoalAchievementAnalyzer goalAchievementAnalyzer;
    private final SkillGrowthTracker skillGrowthTracker;
    private final InsightsHistoryService historyService;
    private final InsightsAuditService auditService;
    private final InsightExportService exportService;

    public LearningInsightsController(InsightsService insightsService, InsightsMapper mapper,
                                       WeakTopicAnalyzer weakTopicAnalyzer, StrongTopicAnalyzer strongTopicAnalyzer,
                                       ConceptMasteryAnalyzer conceptMasteryAnalyzer,
                                       LearningTrendAnalyzer learningTrendAnalyzer,
                                       TimeBasedPerformanceAnalyzer timeBasedPerformanceAnalyzer,
                                       GoalAchievementAnalyzer goalAchievementAnalyzer,
                                       SkillGrowthTracker skillGrowthTracker,
                                       InsightsHistoryService historyService, InsightsAuditService auditService,
                                       InsightExportService exportService) {
        this.insightsService = insightsService;
        this.mapper = mapper;
        this.weakTopicAnalyzer = weakTopicAnalyzer;
        this.strongTopicAnalyzer = strongTopicAnalyzer;
        this.conceptMasteryAnalyzer = conceptMasteryAnalyzer;
        this.learningTrendAnalyzer = learningTrendAnalyzer;
        this.timeBasedPerformanceAnalyzer = timeBasedPerformanceAnalyzer;
        this.goalAchievementAnalyzer = goalAchievementAnalyzer;
        this.skillGrowthTracker = skillGrowthTracker;
        this.historyService = historyService;
        this.auditService = auditService;
        this.exportService = exportService;
    }

    @GetMapping("/report/{studentId}")
    public PersonalizedLearningReportResponse report(@PathVariable Long studentId) {
        return mapper.toResponse(insightsService.preview(studentId));
    }

    @PostMapping("/report/{studentId}/generate")
    public PersonalizedLearningReportResponse generate(@PathVariable Long studentId) {
        return mapper.toResponse(insightsService.generate(studentId));
    }

    @GetMapping("/progress/{studentId}")
    public PersonalizedLearningReportResponse progress(@PathVariable Long studentId) {
        return mapper.toResponse(insightsService.preview(studentId));
    }

    @GetMapping("/weak-topics/{studentId}")
    public List<TopicInsight> weakTopics(@PathVariable Long studentId,
                                          @RequestParam(defaultValue = "5") int limit) {
        return weakTopicAnalyzer.analyze(insightsService.buildContext(studentId), limit);
    }

    @GetMapping("/strong-topics/{studentId}")
    public List<TopicInsight> strongTopics(@PathVariable Long studentId,
                                            @RequestParam(defaultValue = "5") int limit) {
        return strongTopicAnalyzer.analyze(insightsService.buildContext(studentId), limit);
    }

    @GetMapping("/concept-mastery/{studentId}")
    public List<TopicInsight> conceptMastery(@PathVariable Long studentId) {
        return conceptMasteryAnalyzer.analyze(insightsService.buildContext(studentId));
    }

    @GetMapping("/trends/{studentId}")
    public LearningTrendInsight trends(@PathVariable Long studentId) {
        return learningTrendAnalyzer.analyze(insightsService.buildContext(studentId));
    }

    @GetMapping("/time-performance/{studentId}")
    public List<TimeWindowPerformance> timePerformance(@PathVariable Long studentId) {
        return timeBasedPerformanceAnalyzer.analyze(insightsService.buildContext(studentId));
    }

    @GetMapping("/goals/{studentId}")
    public GoalAchievementInsight goals(@PathVariable Long studentId) {
        return goalAchievementAnalyzer.analyze(insightsService.buildContext(studentId));
    }

    @GetMapping("/skill-growth/{studentId}")
    public List<SkillGrowthInsight> skillGrowth(@PathVariable Long studentId) {
        return skillGrowthTracker.analyze(insightsService.buildContext(studentId));
    }

    @GetMapping("/actionable/{studentId}")
    public List<ActionableInsight> actionable(@PathVariable Long studentId) {
        return insightsService.preview(studentId).actionableInsights();
    }

    @GetMapping("/teacher-dashboard")
    public TeacherInsightDashboardResponse teacherDashboard(
            @RequestParam(required = false) List<Long> studentIds) {
        return mapper.toResponse(insightsService.teacherDashboard(studentIds));
    }

    @GetMapping("/history/{studentId}")
    public List<InsightHistory> history(@PathVariable Long studentId) {
        return historyService.forStudent(studentId);
    }

    @GetMapping("/audit")
    public List<InsightAudit> audit(@RequestParam(required = false) Long studentId) {
        return studentId == null ? auditService.recent() : auditService.forStudent(studentId);
    }

    @GetMapping("/metrics")
    public InsightsMetrics.InsightsMetricsSnapshot metrics() {
        return insightsService.metricsSnapshot();
    }

    @DeleteMapping("/cache/{studentId}")
    public ResponseEntity<Void> evictCache(@PathVariable Long studentId) {
        insightsService.evictCache(studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export/{studentId}/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long studentId) {
        PersonalizedLearningReport report = insightsService.preview(studentId);
        byte[] pdf = exportService.toPdf(report);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"insight-report-" + studentId + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/export/{studentId}/csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable Long studentId) {
        PersonalizedLearningReport report = insightsService.preview(studentId);
        byte[] csv = exportService.toCsv(report);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"insight-report-" + studentId + ".csv\"")
                .body(csv);
    }
}
