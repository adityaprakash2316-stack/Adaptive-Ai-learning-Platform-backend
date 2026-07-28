package com.smart.tutor.strategy;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strategy Ranking tests (Chapter 9D).
 *
 * Confirms {@link StrategyRanking#selected()}, {@link
 * StrategyRanking#alternatives()}, and {@link
 * StrategyRanking#topMargin()} behave as documented, including the
 * single-candidate (zero margin) and rejects-empty-list cases.
 */
class StrategyRankingTest {

    private StrategyEvaluation evaluation(StrategyType type, double overall) {
        return new StrategyEvaluation(type, new StrategyScore(overall, overall, 0.5, 0.5), type + " rationale");
    }

    @Test
    void constructorRejectsEmptyRankedList() {
        assertThrows(IllegalArgumentException.class, () -> new StrategyRanking(List.of()));
    }

    @Test
    void selectedIsFirstRankedEntry() {
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.5)));

        assertEquals(StrategyType.VISUAL_LEARNING, ranking.selected().strategyType());
    }

    @Test
    void alternativesAreEverythingAfterTheFirstInRankedOrder() {
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.6),
                evaluation(StrategyType.REVISION, 0.3)));

        List<StrategyEvaluation> alternatives = ranking.alternatives();

        assertEquals(2, alternatives.size());
        assertEquals(StrategyType.CODE_FIRST, alternatives.get(0).strategyType());
        assertEquals(StrategyType.REVISION, alternatives.get(1).strategyType());
    }

    @Test
    void alternativesIsEmptyWithSingleCandidate() {
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation(StrategyType.VISUAL_LEARNING, 0.9)));

        assertTrue(ranking.alternatives().isEmpty());
    }

    @Test
    void topMarginIsGapBetweenFirstAndSecondScores() {
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.6)));

        assertEquals(0.3, ranking.topMargin(), 1e-9);
    }

    @Test
    void topMarginIsZeroWithSingleCandidate() {
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation(StrategyType.VISUAL_LEARNING, 0.9)));

        assertEquals(0.0, ranking.topMargin(), 1e-9);
    }

    @Test
    void rankedListIsDefensivelyCopied() {
        List<StrategyEvaluation> mutable = new java.util.ArrayList<>();
        mutable.add(evaluation(StrategyType.VISUAL_LEARNING, 0.9));
        StrategyRanking ranking = new StrategyRanking(mutable);

        mutable.add(evaluation(StrategyType.CODE_FIRST, 0.1));

        assertEquals(1, ranking.ranked().size());
    }
}
