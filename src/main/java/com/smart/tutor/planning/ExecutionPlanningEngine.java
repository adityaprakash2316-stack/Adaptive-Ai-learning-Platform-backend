package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyResult;
import org.springframework.stereotype.Component;

/**
 * Execution Planning Engine (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Coordinates planning: extracts a {@link PlanningContext} from the given {@link
 * StrategyResult} (the one and only place this engine touches a {@code StrategyResult}),
 * hands that context to {@link PlanningAnalyzer} for a {@link PlanningProfile}, hands the
 * profile to {@link ExecutionPlanner} for a {@link PlanningSequence}, and hands both -- plus
 * the original context -- to {@link PlanningFactory} for the finished {@link
 * PlanningBlueprint}. Pure and stateless: no persistence, no metrics, no events. Those belong
 * to {@link ExecutionPlanningService}, which wraps this engine.
 */
@Component
public class ExecutionPlanningEngine {

    private final PlanningAnalyzer analyzer;
    private final ExecutionPlanner planner;
    private final PlanningFactory factory;

    public ExecutionPlanningEngine(PlanningAnalyzer analyzer, ExecutionPlanner planner, PlanningFactory factory) {
        this.analyzer = analyzer;
        this.planner = planner;
        this.factory = factory;
    }

    public PlanningBlueprint plan(StrategyResult strategyResult) {
        PlanningContext context = PlanningContext.from(strategyResult);
        PlanningProfile profile = analyzer.analyze(context);
        PlanningSequence sequence = planner.plan(profile);
        return factory.build(context, profile, sequence);
    }
}
