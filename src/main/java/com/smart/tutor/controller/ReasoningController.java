package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.model.ReasoningAudit;
import com.smart.tutor.model.ReasoningHistory;
import com.smart.tutor.reasoning.ReasoningAuditService;
import com.smart.tutor.reasoning.ReasoningHistoryService;
import com.smart.tutor.reasoning.ReasoningMapper;
import com.smart.tutor.reasoning.ReasoningMetrics;
import com.smart.tutor.reasoning.ReasoningMetricsService;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
import com.smart.tutor.reasoning.ReasoningStatistics;
import com.smart.tutor.reasoning.dto.ReasoningAnalyzeRequest;
import com.smart.tutor.reasoning.dto.ReasoningDTO;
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
 * Reasoning Controller (Chapter 9B -- AI Reasoning Engine).
 *
 * No business logic here -- same rule every controller in this codebase
 * follows (see {@code TimelineController}/{@code DecisionContextController}'s
 * own javadoc). {@code POST /analyze} looks up the student's most
 * recently built-or-served {@code DecisionContext} via the existing
 * {@code DecisionContextService#latestContextForStudent} (added in
 * Chapter 9A's production-hardening pass), hands it to {@link
 * ReasoningService}, and flattens the result via {@link ReasoningMapper}.
 * Never returns a decision, strategy, or execution plan -- only a {@link
 * ReasoningDTO}.
 *
 * <p>The four read endpoints below ({@code /history/{studentId}},
 * {@code /metrics}, {@code /statistics}, {@code /audit}) were deferred
 * from the first pass since they depend on the Reasoning History/Audit/
 * Metrics/Statistics persistence layer -- that layer now exists ({@link
 * ReasoningHistoryService}, {@link ReasoningAuditService}, {@link
 * ReasoningMetricsService}), so they're wired in here the same way
 * {@code DecisionContextController} fronts {@code DecisionContextMetrics}/
 * {@code DecisionContextAudit}: thin pass-throughs, no logic of their
 * own.
 */
@RestController
@RequestMapping("/api/v1/reasoning")
@CrossOrigin(origins = "*")
public class ReasoningController {
    private final DecisionContextService decisionContextService;
    private final ReasoningService reasoningService;
    private final ReasoningMapper mapper;
    private final ReasoningHistoryService historyService;
    private final ReasoningAuditService auditService;
    private final ReasoningMetricsService metricsService;

    public ReasoningController(DecisionContextService decisionContextService,
                                ReasoningService reasoningService,
                                ReasoningMapper mapper,
                                ReasoningHistoryService historyService,
                                ReasoningAuditService auditService,
                                ReasoningMetricsService metricsService) {
        this.decisionContextService = decisionContextService;
        this.reasoningService = reasoningService;
        this.mapper = mapper;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metricsService = metricsService;
    }
    /** Analyzes the student's most recently built-or-served DecisionContext and returns a
     * ReasoningResult, flattened to a ReasoningDTO. 404 if no DecisionContext has been built
     * for this student yet in this process (mirrors DecisionContextController's own
     * {@code /{studentId}} not-found behavior). */
    @PostMapping("/analyze")
    public ResponseEntity<ReasoningDTO> analyze(@RequestBody ReasoningAnalyzeRequest request) {
        return decisionContextService.latestContextForStudent(request.getStudentId())
                .map(this::analyzeContext)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    private ResponseEntity<ReasoningDTO> analyzeContext(DecisionContext context) {
        ReasoningResult result = reasoningService.analyze(context);
        return ResponseEntity.ok(mapper.toDto(result));
    }

    /** Reasoning History rows for one student, most recent first. Empty list (not 404) when
     * no reasoning has ever been recorded for this student -- matches TimelineController's
     * own per-student read convention, since "no history yet" is a normal state, not an
     * error. */
    @GetMapping("/history/{studentId}")
    public List<ReasoningHistory> history(@PathVariable Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** Live, in-process Reasoning Metrics snapshot -- resets on restart. Mirrors
     * DecisionContextController's own {@code /metrics} endpoint. */
    @GetMapping("/metrics")
    public ReasoningMetrics.ReasoningMetricsSnapshot metrics() {
        return metricsService.metrics();
    }

    /** Durable aggregates over every Reasoning History row ever written -- survives a
     * restart, distinct from the live counters {@code /metrics} reports (see {@link
     * ReasoningMetricsService}'s own javadoc for why the two are kept separate). */
    @GetMapping("/statistics")
    public ReasoningStatistics statistics() {
        return metricsService.statistics();
    }

    /** Recent Reasoning Audit rows, filterable by studentId or sessionId, matching
     * DecisionContextController's own {@code /audit} filtering convention. Neither param
     * given -> most recent rows overall. */
    @GetMapping("/audit")
    public List<ReasoningAudit> audit(@RequestParam(required = false) Long studentId,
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
