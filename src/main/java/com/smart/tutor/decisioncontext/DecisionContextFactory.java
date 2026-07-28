package com.smart.tutor.decisioncontext;

import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.dto.memory.MemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.prediction.PredictionResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Decision Context Factory (Chapter 9A).
 *
 * The only supported way to construct a {@link DecisionContext}. Exists
 * as its own class (Factory Pattern) rather than a public constructor or
 * a static method on DecisionContext itself so that {@link
 * DecisionContextAssembler} (the only caller) depends on a small,
 * mockable collaborator in its own tests, and so DecisionContext's own
 * source stays purely about the data it holds, not how it gets built.
 *
 * Does no validation itself -- {@link DecisionValidator} runs on the
 * object *after* this factory hands it back, deliberately kept separate
 * so "build" and "validate" stay two distinct, independently testable
 * steps per the chapter brief's pipeline.
 */
@Component
public class DecisionContextFactory {

    public DecisionContext create(RawMaterials raw) {
        DecisionContext.Builder b = new DecisionContext.Builder();

        b.metadata = DecisionContextMetadata.freshlyBuilt(raw.studentId(), raw.sessionSnapshot() == null
                ? null : raw.sessionSnapshot().sessionId());
        b.studentId = raw.studentId();
        b.session = raw.sessionSnapshot();
        b.currentConcept = raw.currentConcept();
        b.currentDifficulty = bucketDifficulty(raw.prediction());

        b.prediction = raw.prediction();
        b.predictionConfidence = raw.prediction() == null ? 0.0 : raw.prediction().getConfidence();
        b.explanation = raw.explanation();

        b.learningProfile = raw.learningProfile();
        b.memoryContext = raw.memoryContext();
        b.knowledgeGraph = raw.knowledgeGraph() == null
                ? KnowledgeGraphSummary.empty(raw.currentConcept() == null ? null : raw.currentConcept().getId())
                : raw.knowledgeGraph();
        b.behaviorTimeline = raw.behaviorTimeline() == null ? List.of() : raw.behaviorTimeline();

        StudentLearningProfile profile = raw.learningProfile();
        b.learningVelocity = profile == null ? null : profile.getLearningVelocity();
        b.retentionScore = profile == null ? null : profile.getMemoryRetentionScore();
        b.confidenceGrowth = profile == null ? null : profile.getConfidenceTrend();
        b.reasoningGrowth = profile == null ? null : profile.getReasoningScore();
        b.hintDependency = normalizeHintDependency(profile);
        b.masteryTrend = profile == null ? null : profile.getMasteryTrend();
        b.consistencyScore = profile == null ? null : profile.getPersistenceScore();
        b.studyFrequency = profile == null ? null : profile.getStudyFrequency();
        b.improvementIndex = compositeImprovementIndex(profile);

        b.featureSummary = raw.featureSummary() == null ? Map.of() : raw.featureSummary();
        b.currentTimestamp = LocalDateTime.now();
        b.sessionMetadata = raw.sessionMetadata() == null ? Map.of() : raw.sessionMetadata();

        return b.build();
    }

    /** Coarse EASY/MEDIUM/HARD bucketing of the Prediction Engine's continuous 0-1 difficulty
     * recommendation -- Chapter 9B works with the same three difficulty labels
     * {@link com.smart.tutor.model.Concept#getDifficulty()} already uses elsewhere in this codebase,
     * rather than reintroducing a raw float it would have to re-bucket itself. */
    private String bucketDifficulty(PredictionResponse prediction) {
        if (prediction == null) return null;
        double d = prediction.getDifficulty();
        if (d < 0.34) return "EASY";
        if (d < 0.67) return "MEDIUM";
        return "HARD";
    }

    /** averageHintUsage is a raw 0-3 count (see StudentLearningProfileService); Chapter 9B's rules
     * (HintDependencyRule included) want a normalized 0-1 reading like every other signal here. */
    private Double normalizeHintDependency(StudentLearningProfile profile) {
        if (profile == null || profile.getAverageHintUsage() == null) return null;
        return Math.max(0.0, Math.min(1.0, profile.getAverageHintUsage() / 3.0));
    }

    /** Composite of masteryTrend and confidenceTrend -- "is this student's overall trajectory
     * improving," distinct from either single trend alone. Not a chapter-brief-mandated formula
     * (none was specified); documented here rather than left as an unexplained number. */
    private Double compositeImprovementIndex(StudentLearningProfile profile) {
        if (profile == null) return null;
        Double mastery = profile.getMasteryTrend();
        Double confidence = profile.getConfidenceTrend();
        if (mastery == null && confidence == null) return null;
        double m = mastery == null ? 0.0 : mastery;
        double c = confidence == null ? 0.0 : confidence;
        int count = (mastery == null ? 0 : 1) + (confidence == null ? 0 : 1);
        return (m + c) / count;
    }
}
