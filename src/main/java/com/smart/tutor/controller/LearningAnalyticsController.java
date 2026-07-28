package com.smart.tutor.controller;

import com.smart.tutor.analytics.AnalyticsMapper;
import com.smart.tutor.analytics.AnalyticsStatistics;
import com.smart.tutor.analytics.AnalyticsStatisticsService;
import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.dto.AnalyticsDTO;
import com.smart.tutor.analytics.dto.AnalyticsGenerateRequest;
import com.smart.tutor.model.AnalyticsHistory;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Learning Analytics Controller (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>Named {@code LearningAnalyticsController} rather than {@code AnalyticsController} because
 * {@code com.smart.tutor.controller.AnalyticsController} already exists as a pre-Chapter-9
 * teacher/student dashboard controller (backed by the unrelated {@code
 * com.smart.tutor.service.AnalyticsService} / {@code AnalyticsAgent}). That controller is left
 * completely untouched -- this class lives alongside it under a different name and a different
 * base path ({@code /api/v1/analytics} vs its {@code /api/analytics}), per the brief's own rule
 * to never modify a previous phase.
 *
 * <p>{@code /generate} is the only mutating call (persists a history + audit row). The three GET
 * endpoints are read-only: {@code /student/{studentId}} reads persisted history rows, while
 * {@code /report/{studentId}} and {@code /trends/{studentId}} call {@code
 * LearningAnalyticsService#preview}, which regenerates a fresh report from current history
 * without writing anything -- appropriate for a dashboard that may be polled repeatedly.
 */
@RestController
@RequestMapping("/api/v1/analytics")
public class LearningAnalyticsController {

    private final LearningAnalyticsService analyticsService;
    private final AnalyticsMapper mapper;
    private final AnalyticsStatisticsService statisticsService;

    public LearningAnalyticsController(LearningAnalyticsService analyticsService, AnalyticsMapper mapper,
                                        AnalyticsStatisticsService statisticsService) {
        this.analyticsService = analyticsService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/generate")
    public ResponseEntity<AnalyticsDTO> generate(@Valid @RequestBody AnalyticsGenerateRequest request) {
        LearningAnalyticsReport report = analyticsService.generate(request.studentId());
        return ResponseEntity.ok(mapper.toDto(report));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AnalyticsHistory>> student(@PathVariable Long studentId) {
        return ResponseEntity.ok(analyticsService.historyForStudent(studentId));
    }

    @GetMapping("/trends/{studentId}")
    public ResponseEntity<List<LearningAnalyticsTrend>> trends(@PathVariable Long studentId) {
        LearningAnalyticsReport report = analyticsService.preview(studentId);
        return ResponseEntity.ok(report.trendAnalysis());
    }

    @GetMapping("/report/{studentId}")
    public ResponseEntity<AnalyticsDTO> report(@PathVariable Long studentId) {
        LearningAnalyticsReport report = analyticsService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(report));
    }

    @GetMapping("/statistics")
    public ResponseEntity<AnalyticsStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }
}
