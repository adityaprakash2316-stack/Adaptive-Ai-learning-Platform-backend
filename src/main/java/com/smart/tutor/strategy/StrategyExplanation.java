package com.smart.tutor.strategy;
import com.smart.tutor.decisioncontext.DecisionReason;
import java.util.List;
/**
 * Strategy Explanation (Chapter 9D -- Strategy Selection Engine).
 *
 * The itemized "why" behind a {@link StrategyResult} -- one entry per
 * notable signal {@link StrategyFactory} raised while assembling the
 * selection (e.g. "source diagnosis was not reliable," "top two
 * candidates were nearly tied," "only one candidate strategy was
 * available"). Reuses {@link DecisionReason} rather than inventing a
 * near-duplicate type, the same choice {@code LearningDiagnosisExplanation}
 * makes in Chapter 9C.
 */
public record StrategyExplanation(List<DecisionReason> findings) {
    public static StrategyExplanation of(List<DecisionReason> findings) {
        return new StrategyExplanation(List.copyOf(findings));
    }
    public static StrategyExplanation empty() {
        return new StrategyExplanation(List.of());
    }
}
