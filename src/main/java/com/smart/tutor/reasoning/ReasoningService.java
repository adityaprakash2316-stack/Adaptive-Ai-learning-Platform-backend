package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.event.ReasoningAuditedEvent;
import com.smart.tutor.event.ReasoningCompletedEvent;
import com.smart.tutor.event.ReasoningEventPublisher;
import com.smart.tutor.event.ReasoningFailedEvent;
import com.smart.tutor.event.ReasoningStartedEvent;
import com.smart.tutor.event.ReasoningStoredEvent;
import com.smart.tutor.model.ReasoningAudit;
import com.smart.tutor.model.ReasoningHistory;
import org.springframework.stereotype.Service;

/**
 * Reasoning Service (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * The Service Layer in front of {@link ReasoningEngine} that {@code
 * ReasoningController} depends on, matching this codebase's existing
 * "controllers never call an engine/analyzer directly" convention (see
 * {@code DecisionContextController} -&gt; {@code DecisionContextService}
 * for the Chapter 9A sibling this mirrors). Also the one orchestrating
 * class -- mirroring {@code DecisionContextService}'s own role -- that
 * ties the extract-analyze-assemble pipeline ({@link ReasoningEngine})
 * together with everything the chapter brief's STORE and GENERATE
 * EVENTS sections ask for: {@link ReasoningHistoryService}, {@link
 * ReasoningAuditService}, {@link ReasoningMetrics}, and {@link
 * ReasoningEventPublisher}. Every step it orchestrates already exists as
 * its own independently-testable class; this class adds no new
 * reasoning/analysis logic of its own -- it only sequences existing
 * steps and reports on what happened via events/audit/metrics, the same
 * division of responsibility {@code DecisionContextService} follows for
 * Chapter 9A.
 */
@Service
public class ReasoningService {

    private final ReasoningEngine engine;
    private final ReasoningHistoryService historyService;
    private final ReasoningAuditService auditService;
    private final ReasoningMetrics metrics;
    private final ReasoningEventPublisher events;

    public ReasoningService(ReasoningEngine engine, ReasoningHistoryService historyService,
                             ReasoningAuditService auditService, ReasoningMetrics metrics,
                             ReasoningEventPublisher events) {
        this.engine = engine;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.events = events;
    }

    /** Runs the Reasoning Engine over an already-built DecisionContext, then stores the
     * result to Reasoning History and Reasoning Audit, records it in Reasoning Metrics, and
     * publishes the full Started -&gt; Completed -&gt; Stored -&gt; Audited event sequence -- or,
     * on failure, records the failure in Reasoning Metrics, publishes ReasoningFailedEvent,
     * and rethrows (never swallows an engine failure into a fabricated result). Callers are
     * responsible for supplying a DecisionContext (e.g. via {@code
     * DecisionContextService#latestContextForStudent}) -- this service does not build one
     * itself, keeping "collect the context" (Chapter 9A) and "reason about it" (Chapter 9B)
     * as two separately-owned concerns. */
    public ReasoningResult analyze(DecisionContext context) {
        Long studentId = context.getStudentId();
        Long sessionId = context.getSession() == null ? null : context.getSession().sessionId();
        String contextId = context.getMetadata() == null ? null : context.getMetadata().getContextId();

        events.publishReasoningStarted(new ReasoningStartedEvent(studentId, sessionId, contextId, null));

        long analysisStart = System.nanoTime();
        ReasoningResult result;
        try {
            result = engine.reason(context);
        } catch (RuntimeException e) {
            metrics.recordFailure();
            events.publishReasoningFailed(new ReasoningFailedEvent(studentId, sessionId, contextId,
                    e.getMessage(), null));
            throw e;
        }
        long analysisTimeNanos = System.nanoTime() - analysisStart;

        metrics.recordAnalysis(analysisTimeNanos, result.confidence().overall(),
                result.confidence().isReliable(), result.currentLearningState().name());
        events.publishReasoningCompleted(new ReasoningCompletedEvent(result.reasoningId(), studentId, sessionId,
                result.currentLearningState().name(), result.confidence().overall(), null));

        ReasoningHistory history = historyService.record(result);
        events.publishReasoningStored(new ReasoningStoredEvent(history.getId(), result.reasoningId(),
                studentId, sessionId, null));

        ReasoningAudit audit = auditService.record(result);
        events.publishReasoningAudited(new ReasoningAuditedEvent(audit.getId(), result.reasoningId(),
                studentId, sessionId, audit.isReliable(), audit.getCriticalFindingCount(), null));

        return result;
    }
}
