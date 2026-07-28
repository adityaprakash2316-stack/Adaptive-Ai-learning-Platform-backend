package com.smart.tutor.planning;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.PlanningAudit;
import com.smart.tutor.repository.PlanningAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Planning Audit Service (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Fronts {@code PlanningAuditRepository} the same way {@code StrategyAuditService} fronts
 * {@code StrategyAuditRepository} -- deriving warning-finding counts from a {@link
 * PlanningExplanation} and mapping confidence fields onto an audit row. See {@link
 * PlanningExplanation}'s javadoc for the {@code DecisionReason.isWarning()} accessor this class
 * assumes.
 *
 * <p><b>Forward dependency:</b> {@code PlanningAudit} (model) and {@code PlanningAuditRepository}
 * (repository) ship in the next batch, with the same {@code findByStudentIdOrderByCreatedAtDesc}
 * / {@code findBySessionIdOrderByCreatedAtDesc} / {@code findTop50ByOrderByCreatedAtDesc} query
 * shapes as {@code StrategyAuditRepository}.
 */
@Service
public class PlanningAuditService {

    private final PlanningAuditRepository repository;

    public PlanningAuditService(PlanningAuditRepository repository) {
        this.repository = repository;
    }

    public PlanningAudit record(PlanningBlueprint blueprint) {
        List<DecisionReason> findings = blueprint.explanation().findings();
        long warningCount = blueprint.explanation().warningCount();

        PlanningAudit audit = new PlanningAudit();
        audit.setBlueprintId(blueprint.blueprintId());
        audit.setStrategyId(blueprint.strategyId());
        audit.setStudentId(blueprint.studentId());
        audit.setSessionId(blueprint.sessionId());
        audit.setFindingCount(findings.size());
        audit.setWarningFindingCount((int) warningCount);
        audit.setReliable(blueprint.confidence().isReliable());
        audit.setConfidenceOverall(blueprint.confidence().overall());
        audit.setSequenceCompleteness(blueprint.confidence().sequenceCompleteness());
        audit.setStageCount(blueprint.teachingFlow().size());
        return repository.save(audit);
    }

    public List<PlanningAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<PlanningAudit> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<PlanningAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
