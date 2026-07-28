package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.diagnosis.LearningDiagnosisService;
import com.smart.tutor.model.StrategyAudit;
import com.smart.tutor.model.StrategyHistory;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
import com.smart.tutor.strategy.StrategyAuditService;
import com.smart.tutor.strategy.StrategyHistoryService;
import com.smart.tutor.strategy.StrategyMapper;
import com.smart.tutor.strategy.StrategyMetrics;
import com.smart.tutor.strategy.StrategyMetricsService;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategySelectionService;
import com.smart.tutor.strategy.StrategyStatistics;
import com.smart.tutor.strategy.dto.StrategyDTO;
import com.smart.tutor.strategy.dto.StrategySelectRequest;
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
 * Strategy Controller (Chapter 9D -- Strategy Selection Engine).
 *
 * No business logic here -- same rule every controller in this codebase
 * follows (see {@code LearningDiagnosisController}'s own javadoc, which
 * this class mirrors field-for-field). {@code POST /select} looks up
 * the student's most recently built-or-served {@code DecisionContext}
 * via the existing {@code DecisionContextService#latestContextForStudent},
 * runs it through {@link ReasoningService#analyze} for a fresh {@code
 * ReasoningResult}, hands that to {@link LearningDiagnosisService} for a
 * fresh {@link LearningDiagnosisResult}, and only then hands that
 * result to {@link StrategySelectionService#select} -- the one point in
 * this class where the "receives ONLY LearningDiagnosis" boundary
 * matters: everything upstream of the LearningDiagnosisResult is
 * plumbing this controller owns so a caller can start from nothing but
 * a student id, but {@code StrategySelectionService} itself is never
 * handed anything but that one record. Never returns an execution plan,
 * quiz, hint, or lesson -- only a {@link StrategyDTO}, matching this
 * chapter's "select, never execute" boundary.
 *
 * <p>The four read endpoints below ({@code /history/{studentId}},
 * {@code /metrics}, {@code /statistics}, {@code /audit}) are thin
 * pass-throughs to {@link StrategyHistoryService}, {@link
 * StrategyAuditService}, and {@link StrategyMetricsService}, matching
 * {@code LearningDiagnosisController}'s own equivalents -- no logic of
 * their own.
 */
@RestController
@RequestMapping("/api/v1/strategy")
@CrossOrigin(origins = "*")
public class StrategyController {

    private final DecisionContextService decisionContextService;
    private final ReasoningService reasoningService;
    private final LearningDiagnosisService diagnosisService;
    private final StrategySelectionService selectionService;
    private final StrategyMapper mapper;
    private final StrategyHistoryService historyService;
    private final StrategyAuditService auditService;
    private final StrategyMetricsService metricsService;

    public StrategyController(DecisionContextService decisionContextService,
                               ReasoningService reasoningService,
                               LearningDiagnosisService diagnosisService,
                               StrategySelectionService selectionService,
                               StrategyMapper mapper,
                               StrategyHistoryService historyService,
                               StrategyAuditService auditService,
                               StrategyMetricsService metricsService) {
        this.decisionContextService = decisionContextService;
        this.reasoningService = reasoningService;
        this.diagnosisService = diagnosisService;
        this.selectionService = selectionService;
        this.mapper = mapper;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metricsService = metricsService;
    }

    /** Runs a fresh Reasoning pass over the student's most recently built-or-served
     * DecisionContext, diagnoses the resulting ReasoningResult, selects a teaching strategy
     * from that diagnosis, and returns a StrategyDTO. 404 if no DecisionContext has been built
     * for this student yet in this process (mirrors LearningDiagnosisController's own {@code
     * /analyze} not-found behavior). */
    @PostMapping("/select")
    public ResponseEntity<StrategyDTO> select(@RequestBody StrategySelectRequest request) {
        return decisionContextService.latestContextForStudent(request.getStudentId())
                .map(this::selectStrategyFor)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private ResponseEntity<StrategyDTO> selectStrategyFor(DecisionContext context) {
        ReasoningResult reasoningResult = reasoningService.analyze(context);
        LearningDiagnosisResult diagnosisResult = diagnosisService.diagnose(reasoningResult);
        StrategyResult result = selectionService.select(diagnosisResult);
        return ResponseEntity.ok(mapper.toDto(result));
    }

    /** Strategy History rows for one student, most recent first. Empty list (not 404) when no
     * strategy has ever been selected for this student -- matches LearningDiagnosisController's
     * own per-student read convention, since "no history yet" is a normal state, not an error. */
    @GetMapping("/history/{studentId}")
    public List<StrategyHistory> history(@PathVariable Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** Live, in-process Strategy Metrics snapshot -- resets on restart. Mirrors
     * LearningDiagnosisController's own {@code /metrics} endpoint. */
    @GetMapping("/metrics")
    public StrategyMetrics.StrategyMetricsSnapshot metrics() {
        return metricsService.metrics();
    }

    /** Durable aggregates over every Strategy History row ever written -- survives a restart,
     * distinct from the live counters {@code /metrics} reports (see {@link
     * StrategyMetricsService}'s own javadoc for why the two are kept separate). */
    @GetMapping("/statistics")
    public StrategyStatistics statistics() {
        return metricsService.statistics();
    }

    /** Recent Strategy Audit rows, filterable by studentId or sessionId, matching
     * LearningDiagnosisController's own {@code /audit} filtering convention. Neither param
     * given -> most recent rows overall. */
    @GetMapping("/audit")
    public List<StrategyAudit> audit(@RequestParam(required = false) Long studentId,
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
