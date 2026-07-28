package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Reasoning Factory (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * The only supported way to build a {@link ReasoningResult} -- same
 * Factory Pattern role {@code DecisionContextFactory} plays for {@code
 * DecisionContext} in Chapter 9A. Takes the {@link ReasoningContext}
 * {@link ReasoningEngine} already extracted plus the {@link
 * ReasoningProfile} {@link ReasoningAnalyzer} already computed, and
 * assembles {@link ReasoningConfidence}, {@link ReasoningSummary}, and
 * {@link ReasoningExplanation} around them. Contains no analysis logic
 * of its own beyond confidence/summary/explanation rendering -- every
 * cognitive-state number it uses was already produced by
 * ReasoningAnalyzer.
 */
@Component
public class ReasoningFactory {

    public ReasoningResult build(ReasoningContext rc, ReasoningProfile profile) {
        ReasoningConfidence confidence = buildConfidence(rc, profile);
        ReasoningSummary summary = buildSummary(rc, profile);
        ReasoningExplanation explanation = buildExplanation(rc, profile);

        return new ReasoningResult(
                UUID.randomUUID().toString(),
                rc.studentId(),
                rc.sessionId(),
                rc.contextId(),
                summary,
                confidence,
                profile.currentLearningState(),
                profile.learningStability(),
                profile.knowledgeReadiness(),
                profile.cognitiveReadiness(),
                profile.memoryStatus(),
                explanation,
                profile,
                LocalDateTime.now());
    }

    /** dataCompleteness: fraction of the nine key DecisionContext-derived signals that were
     * actually present. signalConsistency: how closely the trend-based reading (momentum)
     * agrees with the stability-based reading -- large disagreement between "is this student
     * trending up" and "is this student's behavior stable" is itself a reason to trust the
     * overall reasoning less. predictionReliability: passed straight through from the
     * Prediction Engine's own confidence, since Chapter 9B has no independent way to verify
     * a prediction it never re-computes. */
    private ReasoningConfidence buildConfidence(ReasoningContext rc, ReasoningProfile profile) {
        int present = 0;
        int total = 9;
        if (rc.masteryScore() != null) present++;
        if (rc.predictionConfidence() != null) present++;
        if (rc.hasExplanation()) present++;
        if (rc.hasLearningProfile()) present++;
        if (rc.hasMemoryContext()) present++;
        if (rc.knowledgeGraphPresent()) present++;
        if (rc.retentionScore() != null) present++;
        if (rc.consistencyScore() != null) present++;
        if (rc.masteryTrend() != null) present++;
        double dataCompleteness = (double) present / total;

        double signalConsistency = Math.max(0.0, 1.0 - Math.abs(profile.learningMomentum() - profile.learningStability()));
        double predictionReliability = rc.predictionConfidence() == null ? 0.0 : clampUnit(rc.predictionConfidence());

        double overall = 0.4 * dataCompleteness + 0.3 * signalConsistency + 0.3 * predictionReliability;
        return new ReasoningConfidence(round(overall), round(dataCompleteness), round(signalConsistency), round(predictionReliability));
    }

    private ReasoningSummary buildSummary(ReasoningContext rc, ReasoningProfile profile) {
        String headline = "Student " + rc.studentId() + " is currently " + describeState(profile.currentLearningState()) + ".";

        List<String> highlights = new ArrayList<>();
        highlights.add("Learning stability: " + percent(profile.learningStability()) + ".");
        highlights.add("Knowledge readiness: " + percent(profile.knowledgeReadiness())
                + (rc.prerequisitesSatisfied() ? " (prerequisites satisfied)." : " (prerequisites not yet satisfied)."));
        highlights.add("Cognitive readiness: " + percent(profile.cognitiveReadiness()) + ".");
        highlights.add("Cognitive load: " + percent(profile.currentCognitiveLoad()) + ".");
        highlights.add("Memory status: " + profile.memoryStatus() + ".");

        return ReasoningSummary.of(headline, highlights);
    }

    private ReasoningExplanation buildExplanation(ReasoningContext rc, ReasoningProfile profile) {
        List<DecisionReason> findings = new ArrayList<>();

        findings.add(DecisionReason.info("LEARNING_STATE", "Current learning state assessed as " + profile.currentLearningState() + "."));

        if (!rc.hasLearningProfile()) {
            findings.add(DecisionReason.warning("REASONING_NO_LEARNING_PROFILE", "No learning profile available -- several readings fell back to neutral defaults."));
        }
        if (!rc.hasMemoryContext()) {
            findings.add(DecisionReason.warning("REASONING_NO_MEMORY_CONTEXT", "No memory context available -- memory status reported as UNKNOWN."));
        }
        if (!rc.knowledgeGraphPresent()) {
            findings.add(DecisionReason.warning("REASONING_NO_KNOWLEDGE_GRAPH", "No knowledge graph summary available -- knowledge/concept readiness treated conservatively."));
        }
        if (rc.hintDependency() != null && rc.hintDependency() > 0.6) {
            findings.add(DecisionReason.warning("REASONING_HIGH_HINT_DEPENDENCY", "Hint dependency (" + rc.hintDependency() + ") is elevated, lowering attention quality and raising cognitive load."));
        }
        if (rc.masteryTrend() != null && rc.masteryTrend() < -0.15) {
            findings.add(DecisionReason.warning("REASONING_DECLINING_TREND", "Mastery trend (" + rc.masteryTrend() + ") is negative."));
        }
        if (profile.currentLearningState() == ReasoningProfile.LearningState.STRUGGLING) {
            findings.add(DecisionReason.critical("REASONING_STRUGGLING", "Low mastery combined with high hint dependency indicates the student is currently struggling."));
        }

        return ReasoningExplanation.of(findings);
    }

    private String describeState(ReasoningProfile.LearningState state) {
        return switch (state) {
            case EARLY_STAGE -> "in an early stage with limited history";
            case IMPROVING -> "improving";
            case STABLE -> "stable";
            case DECLINING -> "declining";
            case STRUGGLING -> "struggling";
        };
    }

    private String percent(double v) {
        return Math.round(v * 100.0) + "%";
    }

    private double clampUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
