package com.smart.tutor.strategy;
/**
 * Teaching Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * "Each strategy should implement a common interface." Every concrete
 * strategy (VisualLearningStrategy, CodeFirstStrategy, ... one class per
 * {@link StrategyType} constant) is a stateless Spring {@code
 * @Component} implementing this interface; {@link StrategyAnalyzer}
 * asks Spring for {@code List<TeachingStrategy>} and evaluates every
 * bean it receives, rather than switching on {@link StrategyType} in
 * one large if/else chain. Adding, removing, or retuning a strategy
 * never touches StrategyAnalyzer, StrategySelector, or StrategyFactory.
 *
 * Reads a {@link StrategyContext} only -- exactly the data this chapter
 * is allowed to see (everything already flattened off a {@code
 * LearningDiagnosisResult}), never a raw {@code LearningDiagnosisResult}
 * or anything further upstream, keeping the "receives ONLY
 * LearningDiagnosis" boundary intact even at the individual-strategy
 * level.
 */
public interface TeachingStrategy {
    /** Which {@link StrategyType} this implementation represents. */
    StrategyType type();
    /** How well this strategy fits the given diagnosis, on a 0.0-1.0 scale. Pure and
     * side-effect-free -- same context always produces the same score. */
    double score(StrategyContext context);
    /** One short, teacher-readable sentence explaining why this strategy scored the way it
     * did for this context -- becomes the candidate's {@link StrategyEvaluation#rationale()}. */
    String rationale(StrategyContext context);
}
