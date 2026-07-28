package com.smart.tutor.decisionintelligence;

import com.smart.tutor.model.DecisionAudit;
import com.smart.tutor.repository.DecisionAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DecisionAuditService {

    private final DecisionAuditRepository repository;

    public DecisionAuditService(DecisionAuditRepository repository) {
        this.repository = repository;
    }

    public DecisionAudit record(Decision decision) {
        DecisionAudit audit = new DecisionAudit();
        audit.setDecisionId(decision.decisionId());
        audit.setStudentId(decision.studentId());
        audit.setRulesSatisfied(decision.explanation().satisfiedRules().size());
        audit.setRulesFailed(decision.explanation().failedRules().size());
        audit.setAlternativesConsidered(decision.alternatives().size());
        audit.setUsedAiNarrative(decision.explanation().aiGenerated());
        audit.setContextCompleteness(decision.confidence().contextCompleteness());
        return repository.save(audit);
    }

    public List<DecisionAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<DecisionAudit> recent() {
        return repository.findTop200ByOrderByCreatedAtDesc();
    }
}
