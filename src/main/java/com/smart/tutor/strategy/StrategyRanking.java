package com.smart.tutor.strategy;
import java.util.List;
/**
 * Strategy Ranking (Chapter 9D -- Strategy Selection Engine).
 *
 * "Stores ranking scores" -- {@link StrategySelector}'s output: every
 * candidate from a {@link StrategyProfile}, sorted by {@link
 * StrategyScore#overall()} descending. {@link #selected()} is simply
 * the highest-ranked entry; {@link #alternatives()} is everything else,
 * in ranked order, matching the chapter brief's OUTPUT section's
 * "Alternative Strategies" field. A separate class from {@link
 * StrategyProfile} on purpose -- Profile is "every candidate, evaluated,"
 * Ranking is "those candidates, ordered, with a winner declared."
 */
public record StrategyRanking(List<StrategyEvaluation> ranked) {
    public StrategyRanking {
        ranked = List.copyOf(ranked);
        if (ranked.isEmpty()) {
            throw new IllegalArgumentException("StrategyRanking requires at least one ranked StrategyEvaluation.");
        }
    }
    public StrategyEvaluation selected() {
        return ranked.get(0);
    }
    public List<StrategyEvaluation> alternatives() {
        return ranked.size() > 1 ? ranked.subList(1, ranked.size()) : List.of();
    }
    /** The gap between the top-ranked and second-ranked overall scores -- a wide margin means
     * a clear winner, a narrow one means the diagnosis places two-or-more strategies in close
     * contention. Used by {@link StrategyFactory} to compute {@link StrategyConfidence}. Zero
     * when only one candidate was evaluated (no second-place score to compare against). */
    public double topMargin() {
        if (ranked.size() < 2) {
            return 0.0;
        }
        return ranked.get(0).score().overall() - ranked.get(1).score().overall();
    }
}
