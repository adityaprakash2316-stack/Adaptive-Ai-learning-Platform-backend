package com.smart.tutor.controller;

import com.smart.tutor.adaptive.AdaptiveTutorService;
import com.smart.tutor.adaptive.TutorMapper;
import com.smart.tutor.adaptive.TutorMetrics;
import com.smart.tutor.adaptive.TutorMetricsService;
import com.smart.tutor.adaptive.TutorResult;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorStatistics;
import com.smart.tutor.adaptive.dto.TutorDTO;
import com.smart.tutor.adaptive.dto.TutorSessionActionRequest;
import com.smart.tutor.adaptive.dto.TutorStartRequest;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.execution.ExecutionAction;
import com.smart.tutor.execution.ExecutionCheckpoint;
import com.smart.tutor.execution.ExecutionConfidence;
import com.smart.tutor.execution.ExecutionExplanation;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionStage;
import com.smart.tutor.execution.ExecutionStep;
import com.smart.tutor.execution.ExecutionSummary;
import com.smart.tutor.execution.ExecutionValidation;
import com.smart.tutor.model.TutorHistory;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Tutor Controller (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>The eight endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /start}, {@code POST /pause}, {@code POST /resume}, {@code POST /end}, {@code GET
 * /session/{sessionId}}, {@code GET /history/{studentId}}, {@code GET /metrics}, {@code GET
 * /statistics}. Mirrors {@code ExecutionController}'s division of labor -- this class owns
 * request/response mapping only; every actual decision (lifecycle transitions, persistence,
 * metrics, history) lives in {@code AdaptiveTutorService}, {@code TutorSessionService}, and
 * {@code TutorMetricsService}.
 *
 * <p><b>Assumption flagged for verification:</b> {@link #toExecutionPlan(TutorStartRequest)}
 * constructs an {@code ExecutionPlan} from the wire-level {@link TutorStartRequest}, the same
 * boundary bridge {@code ExecutionController#toPlanningBlueprint} performs one chapter upstream.
 * {@code confidence}, {@code summary}, and {@code explanation} are rebuilt minimally (a
 * single-finding {@code ExecutionExplanation} noting the plan was reconstructed from the wire,
 * an {@code ExecutionValidation} recomputed via {@code ExecutionValidation.validate(steps)}
 * rather than trusted from the request) since {@code TutorContext.from(ExecutionPlan)} -- the
 * only place this chapter reads an {@code ExecutionPlan} -- never consults any of the three. If a
 * caller already holds a fully formed {@code ExecutionPlan} in-process (e.g. immediately after
 * {@code ExecutionPlanService#generate} returns one), calling {@code AdaptiveTutorService#start}
 * directly with that object -- bypassing this controller and this reconstruction -- is the
 * lossless path.
 *
 * <p>{@code GET /session/{sessionId}} takes the {@code tutorSessionId} allocated by {@code
 * TutorSession.create} as its path variable (named {@code sessionId} to match the brief's own
 * endpoint spelling verbatim), not the upstream {@code ExecutionPlan#sessionId()} -- a {@code
 * TutorSession} is looked up by its own identity, the same way {@code
 * TutorSessionManager#require} is keyed.
 */
@RestController
@RequestMapping("/api/v1/tutor")
public class TutorController {

    private final AdaptiveTutorService adaptiveTutorService;
    private final TutorMapper mapper;
    private final TutorSessionService sessionService;
    private final TutorMetricsService metricsService;

    public TutorController(AdaptiveTutorService adaptiveTutorService,
                            TutorMapper mapper,
                            TutorSessionService sessionService,
                            TutorMetricsService metricsService) {
        this.adaptiveTutorService = adaptiveTutorService;
        this.mapper = mapper;
        this.sessionService = sessionService;
        this.metricsService = metricsService;
    }

    @PostMapping("/start")
    public ResponseEntity<TutorDTO> start(@Valid @RequestBody TutorStartRequest request) {
        ExecutionPlan plan = toExecutionPlan(request);
        TutorResult result = adaptiveTutorService.start(plan, request.studentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(result));
    }

    @PostMapping("/pause")
    public ResponseEntity<TutorDTO> pause(@Valid @RequestBody TutorSessionActionRequest request) {
        TutorResult result = adaptiveTutorService.pause(request.tutorSessionId());
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @PostMapping("/resume")
    public ResponseEntity<TutorDTO> resume(@Valid @RequestBody TutorSessionActionRequest request) {
        TutorResult result = adaptiveTutorService.resume(request.tutorSessionId());
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @PostMapping("/end")
    public ResponseEntity<TutorDTO> end(@Valid @RequestBody TutorSessionActionRequest request) {
        TutorResult result = adaptiveTutorService.end(request.tutorSessionId());
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<TutorDTO> session(@PathVariable String sessionId) {
        TutorSession session = sessionService.current(sessionId);
        return ResponseEntity.ok(mapper.toDto(session));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<TutorHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(sessionService.historyFor(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<TutorMetrics.TutorMetricsSnapshot> metrics() {
        return ResponseEntity.ok(metricsService.metrics());
    }

    @GetMapping("/statistics")
    public ResponseEntity<TutorStatistics> statistics() {
        return ResponseEntity.ok(metricsService.statistics());
    }

    private ExecutionPlan toExecutionPlan(TutorStartRequest request) {
        List<ExecutionStep> steps = request.steps().stream()
                .map(view -> {
                    ExecutionAction action = ExecutionAction.valueOf(view.action());
                    return new ExecutionStep(
                            view.stepNumber(),
                            action,
                            ExecutionStage.of(action),
                            view.description(),
                            view.objective(),
                            view.expectedOutcome(),
                            view.estimatedDurationMinutes(),
                            view.dependencies(),
                            ExecutionStep.Priority.valueOf(view.priority()));
                })
                .toList();

        List<ExecutionCheckpoint> checkpoints = request.checkpoints().stream()
                .map(view -> new ExecutionCheckpoint(
                        view.stepNumber(),
                        ExecutionCheckpoint.CheckpointType.valueOf(view.type()),
                        view.description() != null ? view.description() : "Reconstructed from wire request.",
                        view.blocking()))
                .toList();

        ExecutionValidation validation = ExecutionValidation.validate(steps);
        ExecutionConfidence confidence = new ExecutionConfidence(
                validation.valid() ? 1.0 : 0.0, 1.0, 1.0);
        ExecutionSummary summary = ExecutionSummary.of(
                "Execution plan " + request.executionPlanId() + " reconstructed from wire request.",
                List.of());
        ExecutionExplanation explanation = ExecutionExplanation.of(List.of(DecisionReason.info(
                "TUTOR_START_REQUEST_RECONSTRUCTED",
                "Execution plan " + request.executionPlanId() + " was reconstructed from a TutorStartRequest; "
                        + "original execution-planning findings are not carried on the wire.")));

        return new ExecutionPlan(
                request.executionPlanId(),
                request.blueprintId(),
                request.studentId(),
                request.sessionId(),
                steps,
                checkpoints,
                confidence,
                summary,
                explanation,
                validation,
                request.estimatedSessionDurationMinutes(),
                request.generatedAt() != null ? request.generatedAt() : LocalDateTime.now());
    }
}
