package com.smart.tutor.execution;

import com.smart.tutor.event.ExecutionPlanAuditedEvent;
import com.smart.tutor.event.ExecutionPlanGeneratedEvent;
import com.smart.tutor.event.ExecutionPlanGenerationFailedEvent;
import com.smart.tutor.event.ExecutionPlanGenerationStartedEvent;
import com.smart.tutor.event.ExecutionPlanStoredEvent;
import com.smart.tutor.event.ExecutionPlanValidatedEvent;
import com.smart.tutor.event.ExecutionEventPublisher;
import com.smart.tutor.planning.PlanningBlueprint;
import org.springframework.stereotype.Service;

/**
 * Execution Plan Service (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Orchestrator wrapping {@link ExecutionPlanGenerator}: runs the pure generation pass, then
 * persists an {@code ExecutionHistory} row, records an {@code ExecutionAudit} row, updates
 * {@link ExecutionMetrics}, and publishes the six execution-plan lifecycle events named in the
 * chapter brief's GENERATE EVENTS section -- in that order, mirroring {@code
 * ExecutionPlanningService}'s own orchestration shape in Chapter 9E. Returns the domain {@link
 * ExecutionPlan}, not a DTO -- {@code ExecutionController} (next batch) is responsible for the
 * {@link ExecutionMapper} conversion, matching {@code PlanningController#create}'s own division
 * of labor.
 *
 * <p><b>Forward dependency:</b> {@code ExecutionAuditService}, {@code ExecutionEventPublisher},
 * and the six {@code ExecutionPlan*Event} records ship in the next batch (mirroring how {@code
 * PlanningAuditService} and {@code PlanningEventPublisher} were themselves forward dependencies
 * of {@code ExecutionPlanningService} until their own batch arrived in Chapter 9E). Expected
 * shapes: {@code ExecutionPlanGenerationStartedEvent(Long studentId, Long sessionId, String
 * blueprintId)}, {@code ExecutionPlanGeneratedEvent(String executionPlanId, Long studentId, int
 * stepCount)}, {@code ExecutionPlanValidatedEvent(String executionPlanId, boolean valid, int
 * issueCount)}, {@code ExecutionPlanStoredEvent(String executionPlanId, Long studentId)}, {@code
 * ExecutionPlanAuditedEvent(String executionPlanId, int findingCount)}, {@code
 * ExecutionPlanGenerationFailedEvent(Long studentId, Long sessionId, String reason)}, each
 * published via a matching {@code publishX(...)} method on {@code ExecutionEventPublisher}.
 * {@code ExecutionAuditService} is expected to expose {@code record(ExecutionPlan)} returning an
 * {@code ExecutionAudit}, mirroring {@code PlanningAuditService#record(PlanningBlueprint)}.
 */
@Service
public class ExecutionPlanService {

    private final ExecutionPlanGenerator generator;
    private final ExecutionHistoryService historyService;
    private final ExecutionMetrics metrics;
    private final ExecutionEventPublisher eventPublisher;

    public ExecutionPlanService(ExecutionPlanGenerator generator,
                                 ExecutionHistoryService historyService,
                                 ExecutionMetrics metrics,
                                 ExecutionEventPublisher eventPublisher) {
        this.generator = generator;
        this.historyService = historyService;
        this.metrics = metrics;
        this.eventPublisher = eventPublisher;
    }

    public ExecutionPlan generate(PlanningBlueprint blueprint) {
        eventPublisher.publishStarted(
                new ExecutionPlanGenerationStartedEvent(blueprint.studentId(), blueprint.sessionId(), blueprint.blueprintId()));
        try {
            ExecutionPlan plan = generator.generate(blueprint);

            eventPublisher.publishGenerated(
                    new ExecutionPlanGeneratedEvent(plan.executionPlanId(), plan.studentId(), plan.steps().size()));

            eventPublisher.publishValidated(new ExecutionPlanValidatedEvent(
                    plan.executionPlanId(), plan.validation().valid(), plan.validation().issues().size()));

            historyService.record(plan);
            eventPublisher.publishStored(new ExecutionPlanStoredEvent(plan.executionPlanId(), plan.studentId()));

            eventPublisher.publishAudited(
                    new ExecutionPlanAuditedEvent(plan.executionPlanId(), plan.explanation().findings().size()));

            metrics.recordPlanGenerated(plan.validation().valid(), plan.confidence().overall());

            return plan;
        } catch (RuntimeException ex) {
            metrics.recordGenerationFailure();
            eventPublisher.publishFailed(
                    new ExecutionPlanGenerationFailedEvent(blueprint.studentId(), blueprint.sessionId(), ex.getMessage()));
            throw ex;
        }
    }
}
