package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.execution.ExecutionAuditService;
import com.smart.tutor.execution.ExecutionHistoryService;
import com.smart.tutor.execution.ExecutionMapper;
import com.smart.tutor.execution.ExecutionMetrics;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionPlanService;
import com.smart.tutor.execution.ExecutionStatistics;
import com.smart.tutor.execution.dto.ExecutionDTO;
import com.smart.tutor.execution.dto.ExecutionGenerateRequest;
import com.smart.tutor.model.ExecutionAudit;
import com.smart.tutor.model.ExecutionHistory;
import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningConfidence;
import com.smart.tutor.planning.PlanningExplanation;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.planning.PlanningSequence;
import com.smart.tutor.planning.PlanningStep;
import com.smart.tutor.planning.PlanningSummary;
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

import java.time.LocalDateTime;
import java.util.List;

/**
 * Execution Controller (Chapter 9F -- Execution Plan Generator).
 *
 * <p>The five endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /generate}, {@code GET /history/{studentId}}, {@code GET /metrics}, {@code GET
 * /statistics}, {@code GET /audit}. Mirrors {@code PlanningController}'s division of labor --
 * this class owns request/response mapping only; every actual decision (generation, persistence,
 * metrics, audit) lives in the {@code execution} package services this controller delegates to.
 *
 * <p><b>Assumption flagged for verification:</b> {@link #toPlanningBlueprint(ExecutionGenerateRequest)}
 * constructs a {@code PlanningBlueprint} from the wire-level {@link ExecutionGenerateRequest}.
 * The chapter brief's INPUT section is explicit that this chapter receives ONLY a {@code
 * PlanningBlueprint}; this method is the one place that boundary is bridged from a plain HTTP
 * request. {@code PlanningBlueprint#explanation()} is rebuilt as a single-finding {@code
 * PlanningExplanation} noting the blueprint was reconstructed from the wire, since the full
 * audit trail of findings that produced the original blueprint is not part of this request's
 * wire shape (see {@link ExecutionGenerateRequest}'s javadoc). If a caller already holds a fully
 * formed {@code PlanningBlueprint} in-process (e.g. immediately after {@code
 * ExecutionPlanningService#plan} returns one), calling {@code ExecutionPlanService#generate}
 * directly with that object -- bypassing this controller and this reconstruction -- is the
 * lossless path.
 */
@RestController
@RequestMapping("/api/v1/execution")
public class ExecutionController {

    private final ExecutionPlanService executionPlanService;
    private final ExecutionMapper mapper;
    private final ExecutionHistoryService historyService;
    private final ExecutionAuditService auditService;
    private final ExecutionMetrics metrics;

    public ExecutionController(ExecutionPlanService executionPlanService,
                                ExecutionMapper mapper,
                                ExecutionHistoryService historyService,
                                ExecutionAuditService auditService,
                                ExecutionMetrics metrics) {
        this.executionPlanService = executionPlanService;
        this.mapper = mapper;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
    }

    @PostMapping("/generate")
    public ResponseEntity<ExecutionDTO> generate(@Valid @RequestBody ExecutionGenerateRequest request) {
        PlanningBlueprint blueprint = toPlanningBlueprint(request);
        ExecutionPlan plan = executionPlanService.generate(blueprint);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(plan));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<ExecutionHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(historyService.forStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<ExecutionMetrics.ExecutionMetricsSnapshot> metrics() {
        return ResponseEntity.ok(metrics.snapshot());
    }

    @GetMapping("/statistics")
    public ResponseEntity<ExecutionStatistics> statistics() {
        return ResponseEntity.ok(historyService.statistics());
    }

    /**
     * Defaults to the 50 most recently audited execution plans. Narrows to a single student or
     * session when the matching query parameter is supplied -- both optional and mutually
     * independent, mirroring {@code PlanningController#audit}.
     */
    @GetMapping("/audit")
    public ResponseEntity<List<ExecutionAudit>> audit(@RequestParam(required = false) Long studentId,
                                                        @RequestParam(required = false) Long sessionId) {
        if (studentId != null) {
            return ResponseEntity.ok(auditService.forStudent(studentId));
        }
        if (sessionId != null) {
            return ResponseEntity.ok(auditService.forSession(sessionId));
        }
        return ResponseEntity.ok(auditService.recent());
    }

    private PlanningBlueprint toPlanningBlueprint(ExecutionGenerateRequest request) {
        List<PlanningStep> steps = request.teachingFlow().stream()
                .map(view -> new PlanningStep(
                        view.order(),
                        PlanningStep.StageType.valueOf(view.stage()),
                        view.label(),
                        view.description()))
                .toList();
        PlanningSequence teachingFlow = new PlanningSequence(steps);

        PlanningConfidence confidence = new PlanningConfidence(
                request.confidenceOverall(), request.strategyConfidence(), request.sequenceCompleteness());

        PlanningSummary summary = PlanningSummary.of(
                request.headline() != null ? request.headline()
                        : "Blueprint " + request.blueprintId() + " reconstructed from wire request.",
                request.highlights());

        PlanningExplanation explanation = PlanningExplanation.of(List.of(DecisionReason.info(
                "EXECUTION_GENERATE_REQUEST_RECONSTRUCTED",
                "Blueprint " + request.blueprintId() + " was reconstructed from an ExecutionGenerateRequest; "
                        + "original planning findings are not carried on the wire.")));

        return new PlanningBlueprint(
                request.blueprintId(),
                request.studentId(),
                request.sessionId(),
                request.strategyId(),
                StrategyType.valueOf(request.selectedStrategy()),
                confidence,
                teachingFlow,
                PlanningProfile.DifficultyProgression.valueOf(request.difficultyProgression()),
                request.practicePosition(),
                request.assessmentPosition(),
                request.revisionPosition(),
                summary,
                explanation,
                request.blueprintCreatedAt() != null ? request.blueprintCreatedAt() : LocalDateTime.now());
    }
}
