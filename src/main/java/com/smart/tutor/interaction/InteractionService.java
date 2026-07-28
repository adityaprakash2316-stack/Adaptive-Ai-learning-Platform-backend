package com.smart.tutor.interaction;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Interaction Service (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Orchestrator wrapping {@link StudentInteractionEngine}: runs the pure evaluate-and-advance
 * pass, then persists the resulting {@link InteractionState} back into its own live map, records a
 * durable {@code InteractionHistory} row for every evaluated response, and updates {@link
 * InteractionMetrics} -- mirroring {@code LessonDeliveryService}'s own orchestration shape in
 * Chapter 10C. Returns the domain {@link InteractionResult}, not a DTO -- a future {@code
 * InteractionController} is responsible for the {@code InteractionMapper} conversion, matching
 * {@code LessonController}'s own division of labor from {@code LessonDeliveryService}.
 *
 * <p>One method per brief POST endpoint: {@link #respond(InteractionContext)} ({@code POST
 * /api/v1/interaction/respond}, evaluating a freshly-submitted response) and {@link
 * #evaluate(InteractionContext)} ({@code POST /api/v1/interaction/evaluate}, re-running evaluation
 * against an already-recorded response context) -- both delegate to the same internal coordination
 * pass, since this chapter's evaluation logic is identical regardless of which endpoint triggered
 * it; the distinction is purely which caller-side workflow is invoking it, the same posture {@code
 * LessonDeliveryService#render}/{@code #next} took toward a single internal {@code coordinate}
 * pass in Chapter 10C. Plus read-only facades for the three {@code GET} endpoints. Both write
 * methods accept an already-built {@link InteractionContext} rather than assembling one
 * themselves -- this package never calls {@code TutorSessionManager}, {@code LessonDeliveryService},
 * or {@code ConversationService} directly; that assembly is a future {@code InteractionController}
 * or {@code InteractionMapper} concern.
 *
 * <p><b>Live interaction state:</b> holds its own {@code ConcurrentHashMap<String,
 * InteractionState>} keyed by {@code tutorSessionId} -- a minimal, inlined equivalent of {@code
 * LessonDeliveryService}'s own live state map from Chapter 10C.
 *
 * <p><b>Result assembly:</b> now delegates final {@link InteractionResult} assembly to {@link
 * InteractionFactory} (chapter brief CREATE PACKAGE item 21, delivered this batch) rather than
 * calling {@link InteractionResult#of} directly with an ad hoc random ID -- the single-
 * assembly-call-site handoff {@link InteractionResult}'s own docs forecast, mirroring how {@code
 * LessonDeliveryService} itself calls {@code LessonFactory#build} rather than {@code
 * LessonContent#of} directly in Chapter 10C.
 *
 * <p><b>Forward dependency:</b> a future {@code InteractionAuditService} ships in a later batch,
 * mirroring how {@code LessonAuditService} was itself a forward dependency of {@code
 * LessonDeliveryService} until its own batch arrived in Chapter 10C. The five {@code
 * Interaction*Event} records and {@link com.smart.tutor.event.InteractionEventPublisher} ship in
 * this batch (see the {@code com.smart.tutor.event} package) but are not yet wired into this
 * class's {@link #coordinate} method -- the same intentional, documented gap {@code
 * LessonEventPublisher} itself flags relative to {@code LessonDeliveryService} in Chapter 10C;
 * wiring them in is a reviewed, explicit follow-up change.
 */
@Service
public class InteractionService {

    private final StudentInteractionEngine engine;
    private final InteractionHistoryService historyService;
    private final InteractionMetrics metrics;
    private final InteractionFactory factory;
    private final ConcurrentMap<String, InteractionState> liveStates = new ConcurrentHashMap<>();

    public InteractionService(StudentInteractionEngine engine, InteractionHistoryService historyService,
                               InteractionMetrics metrics, InteractionFactory factory) {
        this.engine = engine;
        this.historyService = historyService;
        this.metrics = metrics;
        this.factory = factory;
    }

    /** {@code POST /api/v1/interaction/respond}. Evaluates the student's response carried on
     * {@code context}, recording it as the next interaction on this session's track. */
    public InteractionResult respond(InteractionContext context) {
        Objects.requireNonNull(context, "context");
        return coordinate(context);
    }

    /** {@code POST /api/v1/interaction/evaluate}. Runs the same evaluate-and-advance pass as
     * {@link #respond(InteractionContext)} -- retained as a distinct method so a future {@code
     * InteractionController} can route the two brief endpoints independently even though today
     * they share one implementation. */
    public InteractionResult evaluate(InteractionContext context) {
        Objects.requireNonNull(context, "context");
        return coordinate(context);
    }

    /** {@code GET /api/v1/interaction/history/{studentId}}. */
    public List<com.smart.tutor.model.InteractionHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** {@code GET /api/v1/interaction/metrics}. */
    public InteractionMetrics.InteractionMetricsSnapshot metricsSnapshot() {
        return metrics.snapshot();
    }

    /** {@code GET /api/v1/interaction/statistics}. */
    public InteractionStatistics statistics() {
        return historyService.statistics();
    }

    private InteractionResult coordinate(InteractionContext context) {
        InteractionState currentState =
                liveStates.computeIfAbsent(context.tutorSessionId(), id -> InteractionState.initial());
        boolean firstInteraction = currentState.interactionCount() == 0;

        // Always re-pairs the caller's context with this service's own live InteractionState --
        // never trusts InteractionState carried on an incoming context, since that state is owned
        // exclusively by this service's liveStates map, mirroring LessonDeliveryService#coordinate
        // recomputing LessonContext from its own liveStates entry in Chapter 10C.
        InteractionContext contextWithState = InteractionContext.of(context.tutorSessionId(), context.studentId(),
                context.sessionId(), context.currentExecutionStep(), context.currentLessonType(),
                context.tutorStatus(), context.responseText(), context.skipped(), context.responseTimeMillis(),
                context.attemptNumber(), context.expectedAnswer(), context.selfReportedConfidence(), currentState);

        StudentInteractionEngine.Outcome outcome = engine.evaluate(contextWithState);
        liveStates.put(context.tutorSessionId(), outcome.state());

        InteractionResult result = factory.build(
                contextWithState,
                outcome.evaluation() == null ? emptyEvaluation() : outcome.evaluation(),
                outcome.state(),
                outcome.summary());

        if (outcome.evaluation() != null) {
            historyService.record(context.tutorSessionId(), contextWithState, outcome.evaluation(), outcome.state(),
                    result);
            if (firstInteraction) {
                metrics.recordInteractionStarted();
            }
            metrics.recordInteractionEvaluated(outcome.evaluation().correctness(),
                    outcome.evaluation().overallScore().value());
        }
        if (outcome.state().isTerminal()) {
            metrics.recordInteractionTrackCompleted();
        }

        return result;
    }

    /** Zero-value evaluation used only for the terminal carry-over case where {@link
     * InteractionManager} produced no new evaluation (see {@code
     * InteractionManager.InteractionDecision#evaluation()}) -- keeps {@link #coordinate} able to
     * always return a well-formed {@link InteractionResult}. */
    private InteractionEvaluation emptyEvaluation() {
        return new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.SKIPPED,
                InteractionScore.zero(),
                InteractionConfidence.inferred(0.0),
                InteractionScore.zero(),
                InteractionScore.zero(),
                InteractionScore.zero(),
                InteractionScore.zero());
    }
}
