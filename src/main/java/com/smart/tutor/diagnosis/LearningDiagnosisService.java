package com.smart.tutor.diagnosis;

import com.smart.tutor.event.LearningDiagnosisAuditedEvent;
import com.smart.tutor.event.LearningDiagnosisCompletedEvent;
import com.smart.tutor.event.LearningDiagnosisEventPublisher;
import com.smart.tutor.event.LearningDiagnosisFailedEvent;
import com.smart.tutor.event.LearningDiagnosisStartedEvent;
import com.smart.tutor.event.LearningDiagnosisStoredEvent;
import com.smart.tutor.model.LearningDiagnosisAudit;
import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.reasoning.ReasoningResult;
import org.springframework.stereotype.Service;

/**
 * Learning Diagnosis Service (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The Service Layer in front of {@link LearningDiagnosisEngine} that
 * {@code LearningDiagnosisController} depends on, matching this
 * codebase's existing "controllers never call an engine/analyzer
 * directly" convention (see {@code ReasoningService} for the Chapter 9B
 * sibling this mirrors). Also the one orchestrating class -- mirroring
 * {@code ReasoningService}'s own role -- that ties the
 * extract-analyze-assemble pipeline ({@link LearningDiagnosisEngine})
 * together with everything the chapter brief's STORE and GENERATE
 * EVENTS sections ask for: {@link LearningDiagnosisHistoryService},
 * {@link LearningDiagnosisAuditService}, {@link LearningDiagnosisMetrics},
 * and {@link LearningDiagnosisEventPublisher}. Every step it
 * orchestrates already exists as its own independently-testable class;
 * this class adds no new classification logic of its own -- it only
 * sequences existing steps and reports on what happened via
 * events/audit/metrics, the same division of responsibility {@code
 * ReasoningService} follows for Chapter 9B.
 *
 * Receives ONLY a {@link ReasoningResult}, same as {@link
 * LearningDiagnosisEngine} -- this service adds persistence/metrics/
 * events around the engine call, it does not widen the chapter's input
 * boundary. Callers are responsible for supplying a fresh ReasoningResult
 * (e.g. via {@code ReasoningService#analyze}) -- this service does not
 * produce one itself, keeping "reason about a student" (Chapter 9B) and
 * "diagnose from that reasoning" (Chapter 9C) as two separately-owned
 * concerns.
 */
@Service
public class LearningDiagnosisService {

    private final LearningDiagnosisEngine engine;
    private final LearningDiagnosisHistoryService historyService;
    private final LearningDiagnosisAuditService auditService;
    private final LearningDiagnosisMetrics metrics;
    private final LearningDiagnosisEventPublisher events;

    public LearningDiagnosisService(LearningDiagnosisEngine engine, LearningDiagnosisHistoryService historyService,
                                     LearningDiagnosisAuditService auditService, LearningDiagnosisMetrics metrics,
                                     LearningDiagnosisEventPublisher events) {
        this.engine = engine;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.events = events;
    }

    /** Runs the Learning Diagnosis Engine over an already-produced ReasoningResult, then
     * stores the result to Diagnosis History and Diagnosis Audit, records it in Diagnosis
     * Metrics, and publishes the full Started -&gt; Completed -&gt; Stored -&gt; Audited event
     * sequence -- or, on failure, records the failure in Diagnosis Metrics, publishes
     * LearningDiagnosisFailedEvent, and rethrows (never swallows an engine failure into a
     * fabricated result). */
    public LearningDiagnosisResult diagnose(ReasoningResult reasoningResult) {
        Long studentId = reasoningResult.studentId();
        Long sessionId = reasoningResult.sessionId();
        String reasoningId = reasoningResult.reasoningId();

        events.publishLearningDiagnosisStarted(new LearningDiagnosisStartedEvent(studentId, sessionId, reasoningId, null));

        long analysisStart = System.nanoTime();
        LearningDiagnosisResult result;
        try {
            result = engine.diagnose(reasoningResult);
        } catch (RuntimeException e) {
            metrics.recordFailure();
            events.publishLearningDiagnosisFailed(new LearningDiagnosisFailedEvent(studentId, sessionId, reasoningId,
                    e.getMessage(), null));
            throw e;
        }
        long analysisTimeNanos = System.nanoTime() - analysisStart;

        metrics.recordDiagnosis(analysisTimeNanos, result.confidence().overall(),
                result.confidence().isReliable(), result.learningStyle().name());
        events.publishLearningDiagnosisCompleted(new LearningDiagnosisCompletedEvent(result.diagnosisId(), studentId,
                sessionId, result.learningStyle().name(), result.confidence().overall(), null));

        LearningDiagnosisHistory history = historyService.record(result);
        events.publishLearningDiagnosisStored(new LearningDiagnosisStoredEvent(history.getId(), result.diagnosisId(),
                studentId, sessionId, null));

        LearningDiagnosisAudit audit = auditService.record(result);
        events.publishLearningDiagnosisAudited(new LearningDiagnosisAuditedEvent(audit.getId(), result.diagnosisId(),
                studentId, sessionId, audit.isReliable(), audit.getCriticalFindingCount(), null));

        return result;
    }
}
