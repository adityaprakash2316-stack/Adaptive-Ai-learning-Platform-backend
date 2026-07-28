package com.smart.tutor.strategy;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import org.springframework.stereotype.Component;
import java.util.List;
/**
 * Strategy Selection Engine (Chapter 9D -- Strategy Selection Engine).
 *
 * "Coordinates strategy selection." The one entry point for this
 * chapter: {@code LearningDiagnosisResult -> StrategyContext
 * (extraction) -> StrategyProfile (evaluation, via every registered
 * TeachingStrategy) -> StrategyRanking (ranking) -> StrategyResult
 * (assembly) -> STOP}, exactly the pipeline the chapter brief's HIGH
 * LEVEL ARCHITECTURE section draws. Deliberately receives ONLY a
 * {@link LearningDiagnosisResult} -- no repository, no other module's
 * client is wired in here or in anything this class calls, so there is
 * no code path by which this chapter could reach past LearningDiagnosis
 * into Reasoning Engine, DecisionContext, Prediction Engine,
 * Explainability Engine, Memory, or Knowledge Graph directly. That
 * one-way dependency is what lets Chapter 9C stay untouched while this
 * chapter is built on top of it, and what will let Chapter 9E depend on
 * StrategyResult the same way this chapter depends on
 * LearningDiagnosisResult.
 *
 * Contains no evaluation, ranking, or assembly logic of its own --
 * {@link StrategyAnalyzer} scores every candidate, {@link
 * StrategySelector} ranks them, {@link StrategyFactory} assembles the
 * final record. This class only sequences the three, plus supplies the
 * candidate list itself (every {@link TeachingStrategy} bean Spring
 * knows about). No persistence, no metrics, no auditing happens here
 * (see {@link StrategySelectionService} for that half of the pipeline).
 *
 * <p><b>Extensibility note</b>: {@code candidates} is injected by Spring
 * as {@code List<TeachingStrategy>} -- every {@code @Component}
 * implementing that interface is picked up automatically. Until this
 * chapter's concrete strategy implementations (VisualLearningStrategy,
 * CodeFirstStrategy, ... one per {@link StrategyType}) are added in a
 * follow-up batch, this list is empty and {@link #select} will fail
 * fast via {@link StrategySelector}'s own {@code
 * IllegalStateException("STRATEGY_NO_CANDIDATES...")} -- intentional:
 * this engine is fully wired today and gains real behavior the moment
 * TeachingStrategy beans exist, with no change to this class required.
 */
@Component
public class StrategySelectionEngine {
    private final List<TeachingStrategy> candidates;
    private final StrategyAnalyzer analyzer;
    private final StrategySelector selector;
    private final StrategyFactory factory;
    public StrategySelectionEngine(List<TeachingStrategy> candidates, StrategyAnalyzer analyzer,
                                    StrategySelector selector, StrategyFactory factory) {
        this.candidates = candidates;
        this.analyzer = analyzer;
        this.selector = selector;
        this.factory = factory;
    }
    /** Runs the full extract -&gt; evaluate -&gt; rank -&gt; assemble pipeline for one
     * LearningDiagnosisResult and returns the resulting StrategyResult. Pure with respect to
     * this class's own state (stateless, thread-safe); any side effects (storing
     * history/audit/metrics) are the caller's responsibility, not this engine's. */
    public StrategyResult select(LearningDiagnosisResult diagnosis) {
        StrategyContext context = StrategyContext.from(diagnosis);
        StrategyProfile profile = analyzer.analyze(context, candidates);
        StrategyRanking ranking = selector.select(profile);
        return factory.build(context, ranking);
    }
}
