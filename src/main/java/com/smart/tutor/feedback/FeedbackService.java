package com.smart.tutor.feedback;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Feedback Service (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Orchestrator wrapping {@link FeedbackEngine}: runs the pure reflect-and-generate pass, then
 * assembles the final {@link FeedbackResult} via {@link FeedbackFactory}, persists a durable
 * {@code FeedbackHistory} row for every generation, and updates {@link FeedbackMetrics} --
 * mirroring {@code InteractionService}'s own orchestration shape exactly from Chapter 10D.
 * Returns the domain {@link FeedbackResult}, not a DTO -- {@code FeedbackController} is
 * responsible for the {@link FeedbackMapper} conversion, matching {@code InteractionController}'s
 * own division of labor from {@code InteractionService}.
 *
 * <p>One method per brief POST endpoint: {@link #generate(ReflectionContext)} ({@code POST
 * /api/v1/feedback/generate}). Plus read-only facades for the three {@code GET} endpoints. Accepts
 * an already-built {@link ReflectionContext} rather than assembling one itself -- this package
 * never calls {@code TutorSessionService}, {@code InteractionService}, {@code ConversationService},
 * or {@code LessonDeliveryService} directly; that assembly is a future {@code FeedbackController}
 * concern, the same INPUT boundary {@code InteractionService} itself holds relative to {@code
 * TutorSessionManager} in Chapter 10D.
 *
 * <p><b>No live session state:</b> unlike {@code InteractionService}'s live {@code
 * InteractionState} map, this class holds none of its own -- {@link ReflectionState} (chapter
 * brief CREATE PACKAGE item 24) is a stateless, recomputed-every-call qualitative band on {@link
 * ReflectionProfile}, not a per-session tracker like {@code InteractionState}, so there is no
 * cross-call state for this service to own or advance. Every {@link #generate(ReflectionContext)}
 * call is independent, consuming only what {@link ReflectionContext} itself carries.
 *
 * <p><b>Forward dependency:</b> a future {@code FeedbackAuditService} would write a {@code
 * FeedbackAudit} row once a session's feedback track completes, mirroring how {@code
 * InteractionAuditService} remains a forward dependency of {@code InteractionService} in Chapter
 * 10D. The five {@code Feedback*Event} records and {@code FeedbackEventPublisher} are a forward
 * dependency of this class for the same documented reason {@code InteractionEventPublisher}
 * itself flags relative to {@code InteractionService} -- wiring them in is a reviewed, explicit
 * follow-up change.
 *
 * <p><b>Bean name collision, resolved:</b> {@code com.smart.tutor.service.FeedbackService} is a
 * pre-existing, unrelated class (an older agent-orchestration-based feedback module, generating a
 * {@code FeedbackResponse} from an LLM {@code FeedbackAgent}). Since Spring's default bean name is
 * the decapitalized simple class name, two {@code @Service}-annotated classes both named {@code
 * FeedbackService} would otherwise collide at context startup. Per this chapter's "Never rewrite
 * completed modules" instruction, that pre-existing class is left untouched; this class is given
 * the explicit bean name {@code "chapter10eFeedbackService"} below instead, so both coexist.
 */
@Service("chapter10eFeedbackService")
public class FeedbackService {

    private final FeedbackEngine engine;
    private final FeedbackFactory factory;
    private final FeedbackHistoryService historyService;
    private final FeedbackMetrics metrics;

    public FeedbackService(FeedbackEngine engine, FeedbackFactory factory, FeedbackHistoryService historyService,
                            FeedbackMetrics metrics) {
        this.engine = engine;
        this.factory = factory;
        this.historyService = historyService;
        this.metrics = metrics;
    }

    /** {@code POST /api/v1/feedback/generate}. Runs one full reflect-and-generate pass for {@code
     * context}, persists it, and records metrics. */
    public FeedbackResult generate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        FeedbackEngine.Outcome outcome = engine.generate(context);
        FeedbackResult result = factory.build(context, outcome);

        historyService.record(context, outcome.profile(), result);

        boolean reliable = result.feedbackConfidence().isReliable();
        metrics.recordFeedbackGenerated(result.feedbackType(), result.feedbackConfidence().overall(),
                outcome.profile().currentSessionPerformance(), reliable);
        if (result.feedbackType() == FeedbackResult.FeedbackType.SESSION_SUMMARY) {
            metrics.recordFeedbackTrackCompleted();
        }

        return result;
    }

    /** {@code GET /api/v1/feedback/history/{studentId}}. */
    public List<com.smart.tutor.model.FeedbackHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** {@code GET /api/v1/feedback/metrics}. */
    public FeedbackMetrics.FeedbackMetricsSnapshot metricsSnapshot() {
        return metrics.snapshot();
    }

    /** {@code GET /api/v1/feedback/statistics}. */
    public FeedbackStatistics statistics() {
        return historyService.statistics();
    }
}
