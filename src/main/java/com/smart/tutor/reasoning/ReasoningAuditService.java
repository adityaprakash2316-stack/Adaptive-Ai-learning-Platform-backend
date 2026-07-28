package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.ReasoningAudit;
import com.smart.tutor.repository.ReasoningAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Reasoning Audit Service (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * Owns persistence of {@link ReasoningAudit} rows -- same "deliberately
 * dumb" shape as {@link ReasoningHistoryService}: all the "when do we
 * write one of these" logic lives in the orchestrating
 * {@link ReasoningService}, which is the only writer. The chapter brief
 * lists {@code ReasoningAudit.java} + {@code ReasoningAuditRepository.java}
 * without a separate "Service" file, but this codebase's own Chapter 9A
 * convention (Repository Pattern + Service Layer, per the brief's own
 * QUALITY REQUIREMENTS section) always fronts a repository with a
 * service rather than letting the orchestrator touch a repository
 * directly -- so {@code ReasoningAudit} became the JPA entity (paired
 * with {@code ReasoningHistory} the same way) and this class is the
 * thin service in front of it, matching {@code DecisionContextAudit}'s
 * role for Chapter 9A's audit trail.
 */
@Service
public class ReasoningAuditService {

    private final ReasoningAuditRepository repository;

    public ReasoningAuditService(ReasoningAuditRepository repository) {
        this.repository = repository;
    }

    /** Writes one audit row for a freshly produced ReasoningResult. Finding counts are
     * derived from the ReasoningExplanation's severities rather than re-deriving
     * "reliable"/"critical" logic here a second time -- ReasoningConfidence#isReliable and
     * DecisionReason#severity are the single sources of truth for those two questions. */
    public ReasoningAudit record(ReasoningResult result) {
        List<DecisionReason> findings = result.explanation().findings();
        int criticalCount = (int) findings.stream().filter(f -> f.severity() == DecisionReason.Severity.CRITICAL).count();
        int warningCount = (int) findings.stream().filter(f -> f.severity() == DecisionReason.Severity.WARNING).count();

        ReasoningAudit audit = new ReasoningAudit();
        audit.setReasoningId(result.reasoningId());
        audit.setContextId(result.contextId());
        audit.setStudentId(result.studentId());
        audit.setSessionId(result.sessionId());
        audit.setConfidenceOverall(result.confidence().overall());
        audit.setDataCompleteness(result.confidence().dataCompleteness());
        audit.setSignalConsistency(result.confidence().signalConsistency());
        audit.setPredictionReliability(result.confidence().predictionReliability());
        audit.setReliable(result.confidence().isReliable());
        audit.setFindingCount(findings.size());
        audit.setCriticalFindingCount(criticalCount);
        audit.setWarningFindingCount(warningCount);

        return repository.save(audit);
    }

    public List<ReasoningAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ReasoningAudit> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<ReasoningAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
