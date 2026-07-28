package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyConfidence;
import com.smart.tutor.strategy.StrategyEvaluation;
import com.smart.tutor.strategy.StrategyExplanation;
import com.smart.tutor.strategy.StrategyRanking;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategyScore;
import com.smart.tutor.strategy.StrategySummary;
import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ExecutionPlanningEngine}.
 *
 * <p>Verifies the engine is a pure coordinator: it extracts exactly one {@link PlanningContext}
 * from the given {@code StrategyResult}, hands it to {@link PlanningAnalyzer}, hands the
 * resulting {@link PlanningProfile} to {@link ExecutionPlanner}, and hands both plus the
 * context to {@link PlanningFactory} -- with no other interactions. Collaborators are mocked
 * so this test exercises coordination only, not their real logic.
 */
@ExtendWith(MockitoExtension.class)
class ExecutionPlanningEngineTest {

    @Mock
    private PlanningAnalyzer analyzer;

    @Mock
    private ExecutionPlanner planner;

    @Mock
    private PlanningFactory factory;

    private ExecutionPlanningEngine engine;

    @BeforeEach
    void setUp() {
        engine = new ExecutionPlanningEngine(analyzer, planner, factory);
    }

    private StrategyResult sampleResult() {
        StrategyEvaluation evaluation = new StrategyEvaluation(StrategyType.VISUAL_LEARNING,
                new StrategyScore(0.8, 0.8, 0.8, 0.8), "reason");
        return new StrategyResult(
                "strategy-1", 1L, 1L, "diag-1",
                new StrategyConfidence(0.8), StrategyType.VISUAL_LEARNING, 0.8, "reason", List.of(),
                StrategySummary.of("headline", List.of()), StrategyExplanation.empty(),
                new StrategyRanking(List.of(evaluation)), LocalDateTime.now());
    }

    private PlanningBlueprint sampleBlueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc")));
        return new PlanningBlueprint(
                "plan-1", 1L, 1L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    @Test
    void planCoordinatesAnalyzerPlannerAndFactoryInOrder() {
        StrategyResult result = sampleResult();
        PlanningProfile profile = new PlanningProfile(
                StrategyType.VISUAL_LEARNING, PlanningProfile.TeachingStyle.VISUAL,
                PlanningProfile.DifficultyProgression.GENTLE, PlanningProfile.ExplanationStyle.ANIMATED,
                PlanningProfile.ExampleStyle.SIMPLE, List.of(PlanningStep.StageType.INTRODUCTION));
        PlanningSequence sequence = new PlanningSequence(List.of());
        PlanningBlueprint expectedBlueprint = sampleBlueprint();

        when(analyzer.analyze(any(PlanningContext.class))).thenReturn(profile);
        when(planner.plan(profile)).thenReturn(sequence);
        when(factory.build(any(PlanningContext.class), any(PlanningProfile.class), any(PlanningSequence.class)))
                .thenReturn(expectedBlueprint);

        PlanningBlueprint actual = engine.plan(result);

        assertThat(actual).isEqualTo(expectedBlueprint);
        verify(analyzer).analyze(any(PlanningContext.class));
        verify(planner).plan(profile);
        verify(factory).build(any(PlanningContext.class), any(PlanningProfile.class), any(PlanningSequence.class));
        verifyNoMoreInteractions(analyzer, planner, factory);
    }
}
