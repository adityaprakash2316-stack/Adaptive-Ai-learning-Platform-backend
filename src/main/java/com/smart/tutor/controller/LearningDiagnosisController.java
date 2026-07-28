package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.diagnosis.LearningDiagnosisAuditService;
import com.smart.tutor.diagnosis.LearningDiagnosisHistoryService;
import com.smart.tutor.diagnosis.LearningDiagnosisMapper;
import com.smart.tutor.diagnosis.LearningDiagnosisMetrics;
import com.smart.tutor.diagnosis.LearningDiagnosisMetricsService;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.diagnosis.LearningDiagnosisService;
import com.smart.tutor.diagnosis.LearningDiagnosisStatistics;
import com.smart.tutor.diagnosis.dto.LearningDiagnosisAnalyzeRequest;
import com.smart.tutor.diagnosis.dto.LearningDiagnosisDTO;
import com.smart.tutor.model.LearningDiagnosisAudit;
import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Learning Diagnosis Controller (Chapter 9C -- Learning Diagnosis Engine).
 *
 * No business logic here -- same rule every controller in this codebase
 * follows (see {@code ReasoningController}'s own javadoc, which this
 * class mirrors). {@code POST /analyze} looks up the student's most
 * recently built-or-served {@code DecisionContext} via the existing
 * {@code DecisionContextService#latestContextForStudent}, runs it
 * through {@link ReasoningService#analyze} to obtain a fresh {@code
 * ReasoningResult}, hands that to {@link LearningDiagnosisService},
 * and flattens the result via {@link LearningDiagnosisMapper}. Never
 * returns a strategy, plan, or recommendation -- only a {@link
 * LearningDiagnosisDTO}, matching this chapter's "diagnose, never
 * prescribe" boundary.
 *
 * <p>The four read endpoints below ({@code /history/{studentId}},
 * {@code /metrics}, {@code /statistics}, {@code /audit}) are thin
 * pass-throughs to {@link LearningDiagnosisHistoryService}, {@link
 * LearningDiagnosisAuditService}, and {@link LearningDiagnosisMetricsService},
 * matching {@code ReasoningController}'s own equivalents -- no logic of
 * their own.
 */
@RestController
@RequestMapping("/api/v1/diagnosis")
@CrossOrigin(origins = "*")
public class LearningDiagnosisController {

    private final DecisionContextService decisionContextService;
    private final ReasoningService reasoningService;
    private final LearningDiagnosisService diagnosisService;
    private final LearningDiagnosisMapper mapper;
    private final LearningDiagnosisHistoryService historyService;
    private final LearningDiagnosisAuditService auditService;
    private final LearningDiagnosisMetricsService metricsService;

    public LearningDiagnosisController(DecisionContextService decisionContextService,
                                        ReasoningService reasoningService,
                                        LearningDiagnosisService diagnosisService,
                                        LearningDiagnosisMapper mapper,
                                        LearningDiagnosisHistoryService historyService,
                                        LearningDiagnosisAuditService auditService,
                                        LearningDiagnosisMetricsService metricsService) {
        this.decisionContextService = decisionContextService;
        this.reasoningService = reasoningService;
        this.diagnosisService = diagnosisService;
        this.mapper = mapper;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metricsService = metricsService;
    }

    /** Runs a fresh Reasoning pass over the student's most recently built-or-served
     * DecisionContext, diagnoses the resulting ReasoningResult, and returns a
     * LearningDiagnosisDTO. 404 if no DecisionContext has been built for this student yet in
     * this process (mirrors ReasoningController's own {@code /analyze} not-found behavior). */
    @PostMapping("/analyze")
    public ResponseEntity<LearningDiagnosisDTO> analyze(@RequestBody LearningDiagnosisAnalyzeRequest request) {
        return decisionContextService.latestContextForStudent(request.getStudentId())
                .map(this::diagnoseContext)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private ResponseEntity<LearningDiagnosisDTO> diagnoseContext(DecisionContext context) {
        ReasoningResult reasoningResult = reasoningService.analyze(context);
        LearningDiagnosisResult result = diagnosisService.diagnose(reasoningResult);
        return ResponseEntity.ok(mapper.toDto(result));
    }

    /** Learning Diagnosis History rows for one student, most recent first. Empty list (not
     * 404) when no diagnosis has ever been recorded for this student -- matches
     * ReasoningController's own per-student read convention, since "no history yet" is a
     * normal state, not an error. */
    @GetMapping("/history/{studentId}")
    public List<LearningDiagnosisHistory> history(@PathVariable Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** Live, in-process Learning Diagnosis Metrics snapshot -- resets on restart. Mirrors
     * ReasoningController's own {@code /metrics} endpoint. */
    @GetMapping("/metrics")
    public LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot metrics() {
        return metricsService.metrics();
    }

    /** Durable aggregates over every Learning Diagnosis History row ever written -- survives
     * a restart, distinct from the live counters {@code /metrics} reports (see {@link
     * LearningDiagnosisMetricsService}'s own javadoc for why the two are kept separate). */
    @GetMapping("/statistics")
    public LearningDiagnosisStatistics statistics() {
        return metricsService.statistics();
    }

    /** Recent Learning Diagnosis Audit rows, filterable by studentId or sessionId, matching
     * ReasoningController's own {@code /audit} filtering convention. Neither param given ->
     * most recent rows overall. */
    @GetMapping("/audit")
    public List<LearningDiagnosisAudit> audit(@RequestParam(required = false) Long studentId,
                                               @RequestParam(required = false) Long sessionId) {
        if (studentId != null) {
            return auditService.forStudent(studentId);
        }
        if (sessionId != null) {
            return auditService.forSession(sessionId);
        }
        return auditService.recent();
    }
}
