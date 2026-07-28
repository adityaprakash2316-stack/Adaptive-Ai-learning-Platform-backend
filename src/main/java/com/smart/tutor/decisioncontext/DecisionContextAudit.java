package com.smart.tutor.decisioncontext;

import com.smart.tutor.decisioncontext.policy.PolicyEvaluationResult;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import com.smart.tutor.model.DecisionContextAuditRecord;
import com.smart.tutor.repository.DecisionContextAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Decision Context Audit (Chapter 9A).
 *
 * Owns persistence of {@link DecisionContextAuditRecord} rows -- same
 * "deliberately dumb" shape as {@code ExplainabilityService}: all the
 * "when do we write one of these" logic lives in the orchestrating
 * {@code DecisionContextService}, which is the only writer. Kept as its
 * own class so the controller's {@code /audit} read paths can depend on
 * this without depending on the whole build/validate/rule pipeline.
 */
@Service
public class DecisionContextAudit {

    private final DecisionContextAuditRepository repository;

    public DecisionContextAudit(DecisionContextAuditRepository repository) {
        this.repository = repository;
    }

    /** Writes one audit row for a freshly built-and-validated DecisionContext. Missing-data
     * flags are derived from the ValidationReport's finding codes rather than re-deriving
     * "missing" logic here a second time -- DecisionValidator is the single source of truth
     * for what counts as missing. */
    public DecisionContextAuditRecord record(DecisionContext context, ValidationReport validationReport,
                                              PolicyEvaluationResult policyResult, RuleEvaluationReport ruleReport) {
        DecisionContextAuditRecord record = new DecisionContextAuditRecord();
        record.setContextId(context.getMetadata().getContextId());
        record.setStudentId(context.getStudentId());
        record.setSessionId(context.getSession() == null ? null : context.getSession().sessionId());
        record.setContextCreatedAt(context.getCurrentTimestamp());

        record.setValid(validationReport.valid());
        record.setFindingCount(validationReport.findings().size());
        record.setCriticalFindingCount(validationReport.criticalFindings().size());

        record.setPolicySatisfiedCount(policyResult.satisfiedPolicies().size());
        record.setPolicyViolationCount(policyResult.violations().size());

        record.setRuleSatisfiedCount(ruleReport.satisfiedCount());
        record.setRuleFailedCount(ruleReport.failedCount());

        List<String> findingCodes = validationReport.findings().stream().map(DecisionReason::code).toList();
        record.setMissingPrediction(findingCodes.contains("MISSING_PREDICTION"));
        record.setMissingExplanation(findingCodes.contains("MISSING_EXPLANATION"));
        record.setMissingLearningProfile(findingCodes.contains("MISSING_LEARNING_PROFILE"));
        record.setMissingMemory(findingCodes.contains("MISSING_MEMORY"));
        record.setMissingKnowledgeGraph(findingCodes.contains("MISSING_KNOWLEDGE_GRAPH"));
        record.setMissingFeatureSummary(findingCodes.contains("INVALID_FEATURE_SUMMARY"));

        return repository.save(record);
    }

    public List<DecisionContextAuditRecord> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<DecisionContextAuditRecord> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<DecisionContextAuditRecord> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
