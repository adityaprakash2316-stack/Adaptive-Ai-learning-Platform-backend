package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionContext;
import org.springframework.stereotype.Component;

/**
 * Reasoning Engine (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * "Central reasoning module. Coordinates every reasoning operation."
 * The one entry point for this chapter: {@code DecisionContext ->
 * ReasoningContext (extraction) -> ReasoningProfile (analysis) ->
 * ReasoningResult (assembly) -> STOP}, exactly the pipeline the chapter
 * brief's HIGH LEVEL ARCHITECTURE section draws. Deliberately receives
 * ONLY a {@link DecisionContext} -- no repository, no other module's
 * client is wired in here or in anything this class calls, so there is
 * no code path by which this chapter could reach past DecisionContext
 * into Prediction Engine, Explainability Engine, Memory, Knowledge
 * Graph, or Learning Profile directly. That one-way dependency is what
 * lets Chapter 9A stay untouched while this chapter is built on top of
 * it, and what will let Chapter 9C depend on ReasoningResult the same
 * way this chapter depends on DecisionContext -- each chapter reasons
 * over the previous chapter's finished output, never reaches backward
 * past it.
 *
 * Contains no analysis logic of its own -- {@link ReasoningAnalyzer}
 * computes every reading, {@link ReasoningFactory} assembles the final
 * record. This class only sequences the two. No persistence, no
 * metrics, no auditing happens here (see {@code ReasoningService} for
 * that half of the pipeline) -- {@code ReasoningEngine} answers "what
 * does this context mean" and stops, per the brief's "Reasoning Result
 * -> STOP."
 */
@Component
public class ReasoningEngine {
    private final ReasoningAnalyzer analyzer;
    private final ReasoningFactory factory;
    public ReasoningEngine(ReasoningAnalyzer analyzer, ReasoningFactory factory) {
        this.analyzer = analyzer;
        this.factory = factory;
    }
    /** Runs the full extract -&gt; analyze -&gt; assemble pipeline for one DecisionContext and
     * returns the resulting ReasoningResult. Pure with respect to this class's own state
     * (stateless, thread-safe); any side effects (storing history/audit/metrics) are the
     * caller's responsibility, not this engine's. */
    public ReasoningResult reason(DecisionContext context) {
        ReasoningContext reasoningContext = ReasoningContext.from(context);
        ReasoningProfile profile = analyzer.analyze(reasoningContext);
        return factory.build(reasoningContext, profile);
    }
}
