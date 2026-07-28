package com.smart.tutor.strategy;

import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.event.StrategyAuditedEvent;
import com.smart.tutor.event.StrategyEventPublisher;
import com.smart.tutor.event.StrategySelectedEvent;
import com.smart.tutor.event.StrategySelectionFailedEvent;
import com.smart.tutor.event.StrategySelectionStartedEvent;
import com.smart.tutor.event.StrategyStoredEvent;
import com.smart.tutor.model.StrategyAudit;
import com.smart.tutor.model.StrategyHistory;
import org.springframework.stereotype.Service;

/**
 * Strategy Selection Service (Chapter 9D -- Strategy Selection Engine).
 *
 * The Service Layer in front of {@link StrategySelectionEngine} that
 * {@code StrategyController} depends on, matching this codebase's
 * existing "controllers never call an engine/analyzer directly"
 * convention (see {@code LearningDiagnosisService} for the Chapter 9C
 * sibling this mirrors). Also the one orchestrating class -- mirroring
 * {@code LearningDiagnosisService}'s own role -- that ties the
 * evaluate-rank-assemble pipeline ({@link StrategySelectionEngine})
 * together with everything the chapter brief's STORE and GENERATE
 * EVENTS sections ask for: {@link StrategyHistoryService}, {@link
 * StrategyAuditService}, {@link StrategyMetrics}, and {@link
 * StrategyEventPublisher}. Every step it orchestrates already exists as
 * its own independently-testable class; this class adds no new
 * evaluation or ranking logic of its own -- it only sequences existing
 * steps and reports on what happened via events/audit/metrics.
 *
 * Receives ONLY a {@link LearningDiagnosisResult}, same as {@link
 * StrategySelectionEngine} -- this service adds persistence/metrics/
 * events around the engine call, it does not widen the chapter's input
 * boundary. Callers are responsible for supplying a fresh
 * LearningDiagnosisResult (e.g. via {@code LearningDiagnosisService#diagnose})
 * -- this service does not produce one itself, keeping "diagnose a
 * student" (Chapter 9C) and "select a strategy from that diagnosis"
 * (Chapter 9D) as two separately-owned concerns.
 */
@Service
public class StrategySelectionService {

    private final StrategySelectionEngine engine;
    private final StrategyHistoryService historyService;
    private final StrategyAuditService auditService;
    private final StrategyMetrics metrics;
    private final StrategyEventPublisher events;

    public StrategySelectionService(StrategySelectionEngine engine, StrategyHistoryService historyService,
                                     StrategyAuditService auditService, StrategyMetrics metrics,
                                     StrategyEventPublisher events) {
        this.engine = engine;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.events = events;
    }

    /** Runs the Strategy Selection Engine over an already-produced LearningDiagnosisResult,
     * then stores the result to Strategy History and Strategy Audit, records it in Strategy
     * Metrics, and publishes the full Started -&gt; Selected -&gt; Stored -&gt; Audited event
     * sequence -- or, on failure, records the failure in Strategy Metrics, publishes
     * StrategySelectionFailedEvent, and rethrows (never swallows an engine failure into a
     * fabricated result). */
    public StrategyResult select(LearningDiagnosisResult diagnosis) {
        Long studentId = diagnosis.studentId();
        Long sessionId = diagnosis.sessionId();
        String diagnosisId = diagnosis.diagnosisId();

        events.publishStrategySelectionStarted(new StrategySelectionStartedEvent(studentId, sessionId, diagnosisId, null));

        long selectionStart = System.nanoTime();
        StrategyResult result;
        try {
            result = engine.select(diagnosis);
        } catch (RuntimeException e) {
            metrics.recordFailure();
            events.publishStrategySelectionFailed(new StrategySelectionFailedEvent(studentId, sessionId, diagnosisId,
                    e.getMessage(), null));
            throw e;
        }
        long selectionTimeNanos = System.nanoTime() - selectionStart;

        metrics.recordSelection(selectionTimeNanos, result.confidence().overall(),
                result.confidence().isReliable(), result.selectedStrategy().name());
        events.publishStrategySelected(new StrategySelectedEvent(result.strategyId(), studentId, sessionId,
                result.selectedStrategy().name(), result.rankingScore(), null));

        StrategyHistory history = historyService.record(result);
        events.publishStrategyStored(new StrategyStoredEvent(history.getId(), result.strategyId(), studentId, sessionId, null));

        StrategyAudit audit = auditService.record(result);
        events.publishStrategyAudited(new StrategyAuditedEvent(audit.getId(), result.strategyId(), studentId, sessionId,
                audit.isReliable(), audit.getWarningFindingCount(), null));

        return result;
    }
}
