package com.smart.tutor.strategy;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strategy Selector tests (Chapter 9D).
 *
 * "Ranks all candidate strategies. Returns the best one." Confirms
 * {@link StrategySelector#select} sorts by {@link
 * StrategyScore#overall()} descending and throws when no candidates
 * were evaluated, matching the class's own javadoc.
 */
class StrategySelectorTest {

    private final StrategySelector selector = new StrategySelector();

    private StrategyEvaluation evaluation(StrategyType type, double overall) {
        return new StrategyEvaluation(type, new StrategyScore(overall, overall, 0.5, 0.5), type + " rationale");
    }

    @Test
    void selectSortsCandidatesByOverallScoreDescending() {
        StrategyProfile profile = new StrategyProfile(List.of(
                evaluation(StrategyType.REVISION, 0.3),
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.6)));

        StrategyRanking ranking = selector.select(profile);

        assertEquals(StrategyType.VISUAL_LEARNING, ranking.ranked().get(0).strategyType());
        assertEquals(StrategyType.CODE_FIRST, ranking.ranked().get(1).strategyType());
        assertEquals(StrategyType.REVISION, ranking.ranked().get(2).strategyType());
    }

    @Test
    void selectedIsTheHighestRankedEvaluation() {
        StrategyProfile profile = new StrategyProfile(List.of(
                evaluation(StrategyType.REVISION, 0.3),
                evaluation(StrategyType.VISUAL_LEARNING, 0.9)));

        StrategyRanking ranking = selector.select(profile);

        assertEquals(StrategyType.VISUAL_LEARNING, ranking.selected().strategyType());
    }

    @Test
    void selectWithSingleCandidateProducesSingleElementRanking() {
        StrategyProfile profile = new StrategyProfile(List.of(evaluation(StrategyType.REVISION, 0.5)));

        StrategyRanking ranking = selector.select(profile);

        assertEquals(1, ranking.ranked().size());
        assertEquals(StrategyType.REVISION, ranking.selected().strategyType());
        assertTrue(ranking.alternatives().isEmpty());
    }

    @Test
    void selectWithNoCandidatesThrowsIllegalStateException() {
        StrategyProfile profile = new StrategyProfile(List.of());

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> selector.select(profile));
        assertTrue(ex.getMessage().contains("STRATEGY_NO_CANDIDATES"));
    }
}
