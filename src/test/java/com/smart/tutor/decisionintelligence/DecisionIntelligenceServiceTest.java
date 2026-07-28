package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.decisioncontext.health.ContextHealthService;
import com.smart.tutor.decisioncontext.health.ContextIntegrityValidator;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyRepository;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import com.smart.tutor.decisioncontext.rule.DecisionRule;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.HighMasteryRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionIntelligenceServiceTest {

    @Mock private DecisionContextService decisionContextService;
    @Mock private DecisionPolicyRepository policyRepository;
    @Mock private DecisionHistoryService historyService;
    @Mock private DecisionAuditService auditService;
    @Mock private DecisionNarrativeGenerator narrativeGenerator;

    private DecisionIntelligenceService service;

    @BeforeEach
    void setUp() {
        DecisionPolicyService policyService = new DecisionPolicyService(policyRepository);
        List<DecisionRule> rules = List.of(new HighMasteryRule());
        DecisionRuleEngine ruleEngine = new DecisionRuleEngine(rules, policyService);
        ContextHealthService healthService = new ContextHealthService(new ContextIntegrityValidator(30), 30);
        DecisionIntelligenceEngine engine = new DecisionIntelligenceEngine(ruleEngine, new DecisionFactorAnalyzer(),
                new ActionScorer(), new DecisionConfidenceScorer(healthService), new DecisionExplainer());
        DecisionSimulator simulator = new DecisionSimulator(ruleEngine, new DecisionFactorAnalyzer(),
                new ActionScorer(), new DecisionConfidenceScorer(healthService), new DecisionExplainer(), healthService);
        ScenarioComparisonService comparisonService = new ScenarioComparisonService(engine, simulator);

        DecisionContext context = DecisionIntelligenceTestFixtures.contextFor(1L, 0.7, 0.7);
        lenient().when(decisionContextService.latestContextForStudent(1L)).thenReturn(Optional.of(context));
        lenient().when(decisionContextService.latestContextForStudent(99L)).thenReturn(Optional.empty());

        service = new DecisionIntelligenceService(decisionContextService, engine, simulator, comparisonService,
                narrativeGenerator, historyService, auditService);
    }

    @Test
    void decideDoesNotPersist() {
        Decision decision = service.decide(1L);

        assertThat(decision.studentId()).isEqualTo(1L);
        verify(historyService, never()).record(decision);
        verify(auditService, never()).record(decision);
    }

    @Test
    void commitPersistsHistoryAndAudit() {
        Decision decision = service.commit(1L);

        verify(historyService).record(decision);
        verify(auditService).record(decision);
    }

    @Test
    void requiresContextToExistFirst() {
        assertThatThrownBy(() -> service.decide(99L));
    }

    @Test
    void compareRunsBaselineAndScenarios() {
        ScenarioComparison comparison = service.compare(1L,
                List.of(new ScenarioRequest("optimistic", java.util.Map.of("masteryLevel", 0.99))));

        assertThat(comparison.scenarios()).hasSize(1);
        assertThat(comparison.baseline().scenarioName()).isEqualTo("baseline");
    }

    private static void assertThatThrownBy(org.junit.jupiter.api.function.Executable executable) {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, executable);
    }
}
