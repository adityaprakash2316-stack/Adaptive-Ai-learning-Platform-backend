package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.LearningDiagnosisAudit;
import com.smart.tutor.repository.LearningDiagnosisAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Learning Diagnosis Audit Service (Chapter 9C -- Learning Diagnosis Engine).
 *
 * Owns persistence of {@link LearningDiagnosisAudit} rows -- same
 * "deliberately dumb" shape as {@link LearningDiagnosisHistoryService}:
 * all the "when do we write one of these" logic lives in the
 * orchestrating {@link LearningDiagnosisService}, which is the only
 * writer. The chapter brief lists {@code LearningDiagnosisAudit.java} +
 * {@code LearningDiagnosisAuditRepository.java} without a separate
 * "Service" file, but this codebase's own Chapter 9B convention
 * ({@code ReasoningAuditService} fronting {@code ReasoningAudit}) always
 * fronts a repository with a service rather than letting the
 * orchestrator touch a repository directly -- so this class mirrors
 * that role for the diagnosis audit trail.
 */
@Service
public class LearningDiagnosisAuditService {

    private final LearningDiagnosisAuditRepository repository;

    public LearningDiagnosisAuditService(LearningDiagnosisAuditRepository repository) {
        this.repository = repository;
    }

    /** Writes one audit row for a freshly produced LearningDiagnosisResult. Finding counts
     * are derived from the LearningDiagnosisExplanation's severities rather than re-deriving
     * "reliable"/"critical" logic here a second time -- LearningDiagnosisConfidence#isReliable
     * and DecisionReason#severity are the single sources of truth for those two questions. */
    public LearningDiagnosisAudit record(LearningDiagnosisResult result) {
        List<DecisionReason> findings = result.diagnosisExplanation().findings();
        int criticalCount = (int) findings.stream().filter(f -> f.severity() == DecisionReason.Severity.CRITICAL).count();
        int warningCount = (int) findings.stream().filter(f -> f.severity() == DecisionReason.Severity.WARNING).count();

        LearningDiagnosisAudit audit = new LearningDiagnosisAudit();
        audit.setDiagnosisId(result.diagnosisId());
        audit.setReasoningId(result.reasoningId());
        audit.setStudentId(result.studentId());
        audit.setSessionId(result.sessionId());
        audit.setConfidenceOverall(result.confidence().overall());
        audit.setSourceReliability(result.confidence().sourceReliability());
        audit.setClassificationConsistency(result.confidence().classificationConsistency());
        audit.setReliable(result.confidence().isReliable());
        audit.setFindingCount(findings.size());
        audit.setCriticalFindingCount(criticalCount);
        audit.setWarningFindingCount(warningCount);

        return repository.save(audit);
    }

    public List<LearningDiagnosisAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<LearningDiagnosisAudit> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<LearningDiagnosisAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
