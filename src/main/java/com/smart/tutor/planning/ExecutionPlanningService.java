package com.smart.tutor.planning;

import com.smart.tutor.event.PlanningAuditedEvent;
import com.smart.tutor.event.PlanningCompletedEvent;
import com.smart.tutor.event.PlanningEventPublisher;
import com.smart.tutor.event.PlanningFailedEvent;
import com.smart.tutor.event.PlanningStartedEvent;
import com.smart.tutor.event.PlanningStoredEvent;
import com.smart.tutor.strategy.StrategyResult;
import org.springframework.stereotype.Service;

/**
 * Execution Planning Service (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Orchestrator wrapping {@link ExecutionPlanningEngine}: runs the pure planning pass, then
 * persists a {@code PlanningHistory} row, records a {@code PlanningAudit} row, updates {@link
 * PlanningMetrics}, and publishes the five planning lifecycle events -- in that order, mirroring
 * {@code StrategySelectionService}'s own orchestration shape. Returns the domain {@link
 * PlanningBlueprint}, not a DTO -- {@code PlanningController} (next batch) is responsible for
 * the {@link PlanningMapper} conversion, matching {@code StrategyController#select}'s own
 * division of labor.
 *
 * <p><b>Forward dependency:</b> {@code PlanningEventPublisher} and the five {@code Planning*
 * Event} records ship in the next batch (event/). Their expected shape:
 * {@code PlanningStartedEvent(Long studentId, Long sessionId, String strategyId)},
 * {@code PlanningStoredEvent(String blueprintId, Long studentId)},
 * {@code PlanningAuditedEvent(String blueprintId, int findingCount)},
 * {@code PlanningCompletedEvent(String blueprintId, Long studentId, StrategyType
 * selectedStrategy)}, {@code PlanningFailedEvent(Long studentId, Long sessionId, String
 * reason)}, each published via a matching {@code publishX(...)} method on {@code
 * PlanningEventPublisher}.
 */
@Service
public class ExecutionPlanningService {

    private final ExecutionPlanningEngine engine;
    private final PlanningHistoryService historyService;
    private final PlanningAuditService auditService;
    private final PlanningMetrics metrics;
    private final PlanningEventPublisher eventPublisher;

    public ExecutionPlanningService(ExecutionPlanningEngine engine,
                                     PlanningHistoryService historyService,
                                     PlanningAuditService auditService,
                                     PlanningMetrics metrics,
                                     PlanningEventPublisher eventPublisher) {
        this.engine = engine;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.eventPublisher = eventPublisher;
    }

    public PlanningBlueprint plan(StrategyResult strategyResult) {
        eventPublisher.publishStarted(
                new PlanningStartedEvent(strategyResult.studentId(), strategyResult.sessionId(), strategyResult.strategyId()));
        try {
            PlanningBlueprint blueprint = engine.plan(strategyResult);

            historyService.record(blueprint);
            eventPublisher.publishStored(new PlanningStoredEvent(blueprint.blueprintId(), blueprint.studentId()));

            auditService.record(blueprint);
            eventPublisher.publishAudited(
                    new PlanningAuditedEvent(blueprint.blueprintId(), blueprint.explanation().findings().size()));

            metrics.recordPlanCreated(blueprint.selectedStrategy(), blueprint.confidence().overall());
            eventPublisher.publishCompleted(
                    new PlanningCompletedEvent(blueprint.blueprintId(), blueprint.studentId(), blueprint.selectedStrategy()));

            return blueprint;
        } catch (RuntimeException ex) {
            metrics.recordPlanningFailure();
            eventPublisher.publishFailed(
                    new PlanningFailedEvent(strategyResult.studentId(), strategyResult.sessionId(), ex.getMessage()));
            throw ex;
        }
    }
}
