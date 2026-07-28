package com.smart.tutor.strategy;
import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;
/**
 * Strategy Selector (Chapter 9D -- Strategy Selection Engine).
 *
 * "Ranks all candidate strategies. Returns the best one." Turns a
 * {@link StrategyProfile} into a {@link StrategyRanking} by sorting on
 * {@link StrategyScore#overall()} descending -- the only ordering logic
 * in this package, kept in its own class so ranking can change (e.g. a
 * future tie-breaking rule) without touching how candidates are scored
 * ({@link StrategyAnalyzer}) or how the final result is assembled
 * ({@link StrategyFactory}).
 *
 * <p>Throws rather than silently returning an empty/null result when no
 * candidates were evaluated -- an empty {@link StrategyRanking} is a
 * contradiction in terms (there is always meant to be a "best" one), so
 * this surfaces immediately as a configuration problem (no {@link
 * TeachingStrategy} beans registered) rather than propagating a
 * meaningless result deeper into {@link StrategyFactory}.
 */
@Component
public class StrategySelector {
    public StrategyRanking select(StrategyProfile profile) {
        List<StrategyEvaluation> evaluations = profile.evaluations();
        if (evaluations.isEmpty()) {
            throw new IllegalStateException(
                    "STRATEGY_NO_CANDIDATES: no TeachingStrategy beans were evaluated -- register at least one "
                            + "@Component implementing TeachingStrategy before calling StrategySelectionEngine#select.");
        }
        List<StrategyEvaluation> ranked = evaluations.stream()
                .sorted(Comparator.comparingDouble((StrategyEvaluation e) -> e.score().overall()).reversed())
                .toList();
        return new StrategyRanking(ranked);
    }
}
