package com.smart.tutor.execution;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.ExecutionAudit;
import com.smart.tutor.repository.ExecutionAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Execution Audit Service (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Fronts {@code ExecutionAuditRepository} the same way {@code PlanningAuditService} fronts
 * {@code PlanningAuditRepository} -- deriving warning-finding counts from an {@link
 * ExecutionExplanation} and mapping confidence and validation fields onto an audit row. See
 * {@link ExecutionExplanation}'s javadoc for the {@code DecisionReason.isWarning()} accessor
 * this class assumes (an assumption already baked into {@link ExecutionExplanation} in Batch 1,
 * not introduced here).
 *
 * <p><b>Wiring note:</b> the Batch 1 {@code ExecutionPlanService#generate} publishes an {@code
 * ExecutionPlanAuditedEvent} but does not call {@link #record(ExecutionPlan)} beforehand, unlike
 * Chapter 9E's {@code ExecutionPlanningService#plan}, which calls {@code
 * PlanningAuditService#record} immediately before publishing its equivalent event. Since {@code
 * ExecutionPlanService} is a completed module, that wiring gap is intentionally left as-is here
 * rather than patched -- flagging it for a future batch or an explicit, reviewed follow-up
 * change to {@code ExecutionPlanService}. This service is otherwise complete and ready to be
 * called with {@code auditService.record(plan)} once that wiring lands.
 */
@Service
public class ExecutionAuditService {

    private final ExecutionAuditRepository repository;

    public ExecutionAuditService(ExecutionAuditRepository repository) {
        this.repository = repository;
    }

    public ExecutionAudit record(ExecutionPlan plan) {
        List<DecisionReason> findings = plan.explanation().findings();
        long warningCount = plan.explanation().warningCount();

        ExecutionAudit audit = new ExecutionAudit();
        audit.setExecutionPlanId(plan.executionPlanId());
        audit.setBlueprintId(plan.blueprintId());
        audit.setStudentId(plan.studentId());
        audit.setSessionId(plan.sessionId());
        audit.setFindingCount(findings.size());
        audit.setWarningFindingCount((int) warningCount);
        audit.setValid(plan.validation().valid());
        audit.setConfidenceOverall(plan.confidence().overall());
        audit.setStageCoverage(plan.confidence().stageCoverage());
        audit.setStepCount(plan.steps().size());
        return repository.save(audit);
    }

    public List<ExecutionAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ExecutionAudit> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<ExecutionAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
