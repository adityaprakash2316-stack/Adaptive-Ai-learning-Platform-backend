package com.smart.tutor.controller;

import com.smart.tutor.model.PlanningAudit;
import com.smart.tutor.model.PlanningHistory;
import com.smart.tutor.planning.ExecutionPlanningService;
import com.smart.tutor.planning.PlanningAuditService;
import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningHistoryService;
import com.smart.tutor.planning.PlanningMapper;
import com.smart.tutor.planning.PlanningMetrics;
import com.smart.tutor.planning.PlanningMetricsService;
import com.smart.tutor.planning.PlanningStatistics;
import com.smart.tutor.planning.dto.PlanningCreateRequest;
import com.smart.tutor.planning.dto.PlanningDTO;
import com.smart.tutor.strategy.StrategyConfidence;
import com.smart.tutor.strategy.StrategyEvaluation;
import com.smart.tutor.strategy.StrategyExplanation;
import com.smart.tutor.strategy.StrategyRanking;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategyScore;
import com.smart.tutor.strategy.StrategySummary;
import com.smart.tutor.strategy.StrategyType;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Planning Controller (Chapter 9E -- Execution Planning Engine).
 *
 * <p>The five endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /create}, {@code GET /history/{studentId}}, {@code GET /metrics}, {@code GET
 * /statistics}, {@code GET /audit}. Mirrors {@code StrategyController}'s division of labor --
 * this class owns request/response mapping only; every actual decision (planning, persistence,
 * metrics, audit) lives in the {@code planning} package services this controller delegates to.
 *
 * <p><b>Assumption flagged for verification:</b> {@link #toStrategyResult(PlanningCreateRequest)}
 * constructs a {@code StrategyResult} from the wire-level {@link PlanningCreateRequest}. This
 * batch does not have source access to {@code StrategyResult} or {@code StrategyConfidence}
 * (Chapter 9D, {@code strategy} package); the constructor shapes used below are inferred purely
 * from how {@link com.smart.tutor.planning.PlanningContext#from} reads a {@code StrategyResult}
 * -- {@code strategyId()}, {@code studentId()}, {@code sessionId()}, {@code diagnosisId()},
 * {@code selectedStrategy()}, {@code confidence().overall()}, {@code confidence().isReliable()},
 * {@code rankingScore()}, {@code selectionReason()}, {@code alternativeStrategies()}, {@code
 * timestamp()} -- and from {@code StrategyConfidence}'s inferred single-{@code overall}-field
 * shape (mirroring how {@link com.smart.tutor.planning.PlanningConfidence#isReliable()} is a
 * computed 0.6 threshold rather than a stored field, per that record's own javadoc). If the real
 * {@code StrategyResult}/{@code StrategyConfidence} constructors differ, only this one method
 * needs to change -- nothing else in the {@code planning} package touches either type directly.
 */
@RestController
@RequestMapping("/api/v1/planning")
public class PlanningController {

    private final ExecutionPlanningService executionPlanningService;
    private final PlanningMapper mapper;
    private final PlanningHistoryService historyService;
    private final PlanningAuditService auditService;
    private final PlanningMetricsService metricsService;

    public PlanningController(ExecutionPlanningService executionPlanningService,
                               PlanningMapper mapper,
                               PlanningHistoryService historyService,
                               PlanningAuditService auditService,
                               PlanningMetricsService metricsService) {
        this.executionPlanningService = executionPlanningService;
        this.mapper = mapper;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metricsService = metricsService;
    }

    @PostMapping("/create")
    public ResponseEntity<PlanningDTO> create(@Valid @RequestBody PlanningCreateRequest request) {
        StrategyResult strategyResult = toStrategyResult(request);
        PlanningBlueprint blueprint = executionPlanningService.plan(strategyResult);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(blueprint));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<PlanningHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(historyService.forStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<PlanningMetrics.PlanningMetricsSnapshot> metrics() {
        return ResponseEntity.ok(metricsService.metrics());
    }

    @GetMapping("/statistics")
    public ResponseEntity<PlanningStatistics> statistics() {
        return ResponseEntity.ok(metricsService.statistics());
    }

    /**
     * Defaults to the 50 most recently audited blueprints. Narrows to a single student or
     * session when the matching query parameter is supplied -- both optional and mutually
     * independent, mirroring {@code StrategyController#audit}.
     */
    @GetMapping("/audit")
    public ResponseEntity<List<PlanningAudit>> audit(@RequestParam(required = false) Long studentId,
                                                       @RequestParam(required = false) Long sessionId) {
        if (studentId != null) {
            return ResponseEntity.ok(auditService.forStudent(studentId));
        }
        if (sessionId != null) {
            return ResponseEntity.ok(auditService.forSession(sessionId));
        }
        return ResponseEntity.ok(auditService.recent());
    }

    private StrategyResult toStrategyResult(PlanningCreateRequest request) {
        List<StrategyType> alternatives = request.alternativeStrategies().stream()
                .map(StrategyType::valueOf)
                .toList();
        StrategyType selectedStrategy = StrategyType.valueOf(request.selectedStrategy());
        StrategyConfidence confidence = new StrategyConfidence(request.strategyConfidenceOverall());

        StrategyEvaluation selectedEvaluation = new StrategyEvaluation(selectedStrategy,
                new StrategyScore(request.rankingScore(), request.rankingScore(), request.strategyConfidenceOverall(),
                        request.strategyConfidenceOverall()),
                request.selectionReason());
        StrategyRanking ranking = new StrategyRanking(List.of(selectedEvaluation));
        StrategySummary teacherSummary = StrategySummary.of(
                "Strategy " + selectedStrategy + " selected via planning request.", List.of());
        StrategyExplanation explanation = StrategyExplanation.empty();

        return new StrategyResult(
                request.strategyId(),
                request.studentId(),
                request.sessionId(),
                request.diagnosisId(),
                confidence,
                selectedStrategy,
                request.rankingScore(),
                request.selectionReason(),
                alternatives,
                teacherSummary,
                explanation,
                ranking,
                request.strategySelectedAt());
    }
}
