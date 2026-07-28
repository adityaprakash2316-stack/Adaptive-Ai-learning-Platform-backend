package com.smart.tutor.diagnosis;
import com.smart.tutor.reasoning.ReasoningResult;
import org.springframework.stereotype.Component;
/**
 * Learning Diagnosis Engine (Chapter 9C -- Learning Diagnosis Engine).
 *
 * "Coordinates the diagnosis process." The one entry point for this
 * chapter: {@code ReasoningResult -> LearningDiagnosisContext
 * (extraction) -> LearningDiagnosisProfile (classification) ->
 * LearningDiagnosisResult (assembly) -> STOP}, exactly the pipeline the
 * chapter brief's HIGH LEVEL ARCHITECTURE section draws. Deliberately
 * receives ONLY a {@link ReasoningResult} -- no repository, no other
 * module's client is wired in here or in anything this class calls, so
 * there is no code path by which this chapter could reach past
 * ReasoningResult into DecisionContext, Prediction Engine,
 * Explainability Engine, Memory, or Knowledge Graph directly. That
 * one-way dependency is what lets Chapter 9B stay untouched while this
 * chapter is built on top of it, and what will let Chapter 9D depend on
 * LearningDiagnosisResult the same way this chapter depends on
 * ReasoningResult -- each chapter diagnoses/decides over the previous
 * chapter's finished output, never reaches backward past it.
 *
 * Contains no classification logic of its own -- {@link
 * LearningDiagnosisAnalyzer} computes every reading, {@link
 * LearningDiagnosisFactory} assembles the final record. This class only
 * sequences the two. No persistence, no metrics, no auditing happens
 * here (see {@code LearningDiagnosisService} for that half of the
 * pipeline) -- {@code LearningDiagnosisEngine} answers "what is this
 * student's current learning condition" and stops, per the brief's
 * "LearningDiagnosis -> STOP."
 */
@Component
public class LearningDiagnosisEngine {
    private final LearningDiagnosisAnalyzer analyzer;
    private final LearningDiagnosisFactory factory;
    public LearningDiagnosisEngine(LearningDiagnosisAnalyzer analyzer, LearningDiagnosisFactory factory) {
        this.analyzer = analyzer;
        this.factory = factory;
    }
    /** Runs the full extract -&gt; analyze -&gt; assemble pipeline for one ReasoningResult and
     * returns the resulting LearningDiagnosisResult. Pure with respect to this class's own
     * state (stateless, thread-safe); any side effects (storing history/audit/metrics) are
     * the caller's responsibility, not this engine's. */
    public LearningDiagnosisResult diagnose(ReasoningResult result) {
        LearningDiagnosisContext context = LearningDiagnosisContext.from(result);
        LearningDiagnosisProfile profile = analyzer.analyze(context);
        return factory.build(context, profile);
    }
}
