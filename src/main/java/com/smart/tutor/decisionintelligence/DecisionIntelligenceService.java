package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DecisionIntelligenceService {

    public static final String DECISION_CACHE = "decisionIntelligenceDecisions";

    private final DecisionContextService decisionContextService;
    private final DecisionIntelligenceEngine engine;
    private final DecisionSimulator simulator;
    private final ScenarioComparisonService scenarioComparisonService;
    private final DecisionNarrativeGenerator narrativeGenerator;
    private final DecisionHistoryService historyService;
    private final DecisionAuditService auditService;

    public DecisionIntelligenceService(DecisionContextService decisionContextService, DecisionIntelligenceEngine engine,
                                        DecisionSimulator simulator, ScenarioComparisonService scenarioComparisonService,
                                        DecisionNarrativeGenerator narrativeGenerator, DecisionHistoryService historyService,
                                        DecisionAuditService auditService) {
        this.decisionContextService = decisionContextService;
        this.engine = engine;
        this.simulator = simulator;
        this.scenarioComparisonService = scenarioComparisonService;
        this.narrativeGenerator = narrativeGenerator;
        this.historyService = historyService;
        this.auditService = auditService;
    }

    public DecisionContext requireLatestContext(Long studentId) {
        return decisionContextService.latestContextForStudent(studentId)
                .orElseThrow(() -> new IllegalStateException(
                        "No DecisionContext exists yet for student " + studentId
                                + " -- build one first via POST /api/v1/decision/context/build"));
    }

    @Cacheable(cacheNames = DECISION_CACHE, key = "#studentId")
    public Decision decide(Long studentId) {
        DecisionContext context = requireLatestContext(studentId);
        return engine.decide(context);
    }

    @CacheEvict(cacheNames = DECISION_CACHE, key = "#studentId")
    public Decision commit(Long studentId) {
        DecisionContext context = requireLatestContext(studentId);
        Decision decision = engine.decide(context);
        historyService.record(decision);
        auditService.record(decision);
        return decision;
    }

    public Decision withAiNarrative(Decision decision) {
        Objects.requireNonNull(decision, "decision");
        return narrativeGenerator.withNarrative(decision);
    }

    public Decision simulate(Long studentId, java.util.Map<String, Double> factorOverrides) {
        DecisionContext context = requireLatestContext(studentId);
        return simulator.simulate(context, factorOverrides);
    }

    public ScenarioComparison compare(Long studentId, List<ScenarioRequest> scenarios) {
        DecisionContext context = requireLatestContext(studentId);
        return scenarioComparisonService.compare(context, scenarios);
    }

    @CacheEvict(cacheNames = DECISION_CACHE, key = "#studentId")
    public void evictCache(Long studentId) {
    }
}
