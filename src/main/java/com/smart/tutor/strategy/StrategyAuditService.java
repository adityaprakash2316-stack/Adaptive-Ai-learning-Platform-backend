package com.smart.tutor.strategy;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.StrategyAudit;
import com.smart.tutor.repository.StrategyAuditRepository;
import org.springframework.stereotype.Service;
import java.util.List;
/**
 * Strategy Audit Service (Chapter 9D -- Strategy Selection Engine).
 *
 * Owns persistence of {@link StrategyAudit} rows -- same "deliberately
 * dumb" shape as {@link StrategyHistoryService}: all the "when do we
 * write one of these" logic lives in the orchestrating {@link
 * StrategySelectionService}, which is the only writer. The chapter
 * brief lists {@code StrategyAudit.java} + {@code
 * StrategyAuditRepository.java} without a separate "Service" file, but
 * this codebase's own Chapter 9C convention ({@code
 * LearningDiagnosisAuditService} fronting {@code LearningDiagnosisAudit})
 * always fronts a repository with a service rather than letting the
 * orchestrator touch a repository directly -- so this class mirrors
 * that role for the strategy audit trail.
 */
@Service
public class StrategyAuditService {
    private final StrategyAuditRepository repository;
    public StrategyAuditService(StrategyAuditRepository repository) {
        this.repository = repository;
    }
    /** Writes one audit row for a freshly produced StrategyResult. Finding counts are derived
     * from the StrategyExplanation's severities rather than re-deriving "reliable"/"critical"
     * logic here a second time -- StrategyConfidence#isReliable and DecisionReason#severity
     * are the single sources of truth for those two questions. */
    public StrategyAudit record(StrategyResult result) {
        List<DecisionReason> findings = result.explanation().findings();
        int warningCount = (int) findings.stream().filter(f -> f.severity() == DecisionReason.Severity.WARNING).count();
        StrategyAudit audit = new StrategyAudit();
        audit.setStrategyId(result.strategyId());
        audit.setDiagnosisId(result.diagnosisId());
        audit.setStudentId(result.studentId());
        audit.setSessionId(result.sessionId());
        audit.setConfidenceOverall(result.confidence().overall());
        audit.setDiagnosisReliability(result.confidence().diagnosisReliability());
        audit.setRankingMargin(result.confidence().rankingMargin());
        audit.setReliable(result.confidence().isReliable());
        audit.setCandidateCount(result.ranking().ranked().size());
        audit.setFindingCount(findings.size());
        audit.setWarningFindingCount(warningCount);
        return repository.save(audit);
    }
    public List<StrategyAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }
    public List<StrategyAudit> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }
    public List<StrategyAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
