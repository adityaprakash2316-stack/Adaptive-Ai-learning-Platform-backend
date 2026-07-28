package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class ScenarioComparisonService {

    private final DecisionIntelligenceEngine engine;
    private final DecisionSimulator simulator;

    public ScenarioComparisonService(DecisionIntelligenceEngine engine, DecisionSimulator simulator) {
        this.engine = engine;
        this.simulator = simulator;
    }

    public ScenarioComparison compare(DecisionContext context, List<ScenarioRequest> scenarioRequests) {
        Objects.requireNonNull(context, "context");
        List<ScenarioRequest> requests = scenarioRequests == null ? List.of() : scenarioRequests;

        Decision baselineDecision = engine.decide(context);
        ScenarioResult baseline = new ScenarioResult("baseline", baselineDecision);

        List<ScenarioResult> scenarios = requests.stream()
                .map(req -> new ScenarioResult(req.name(), simulator.simulate(context, req.factorOverrides())))
                .toList();

        boolean anyChanged = scenarios.stream()
                .anyMatch(s -> s.decision().chosenAction() != baselineDecision.chosenAction());

        return new ScenarioComparison(context.getStudentId(), baseline, scenarios, anyChanged);
    }
}
