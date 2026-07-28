package com.smart.tutor.decisioncontext;

import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.dto.memory.MemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.prediction.PredictionResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Collections;

/**
 * Decision Context (Chapter 9A) -- the "AI Brain Memory" object.
 *
 * A single immutable snapshot of everything Chapter 9B's Cognitive
 * Decision Engine will need in order to reason about one student, at one
 * moment, for one concept -- Prediction, Explanation, Learning Profile,
 * Memory, Knowledge Graph, Behavior Timeline, and Session, already
 * collected, merged, and (once {@link DecisionValidator} has run)
 * validated. This class makes no decisions and contains no branching
 * logic of its own; see DecisionContextBuilder/Assembler/Factory for how
 * one gets built, and DecisionRuleEngine/DecisionValidator for what
 * happens to it next.
 *
 * Immutable and thread-safe by construction: every field is final, every
 * collection handed in is defensively copied to an unmodifiable view, and
 * nothing here exposes a setter. A DecisionContext can therefore be
 * safely cached ({@link DecisionContextCache}), audited
 * ({@link DecisionContextAudit}), and read concurrently by multiple
 * rules in {@link DecisionRuleEngine} without any synchronization.
 *
 * Deliberately NOT built directly -- the only supported construction
 * path is {@link DecisionContextFactory#create}, called by
 * {@link DecisionContextAssembler} once {@link DecisionContextBuilder}
 * has gathered every input. Package-private constructor enforces that.
 */
public final class DecisionContext {

    // Identity / metadata
    private final DecisionContextMetadata metadata;
    private final Long studentId;

    // Session
    private final SessionSnapshot session;
    private final Concept currentConcept;
    private final String currentDifficulty; // from prediction.difficulty, bucketed by DecisionContextAssembler

    // Prediction + Explanation (Chapters 6-8, consumed not modified)
    private final PredictionResponse prediction;
    private final double predictionConfidence;
    private final ExplainabilityRecord explanation; // nullable -- see DecisionValidator

    // Learning Profile (Phase 2, Module 3 digital twin)
    private final StudentLearningProfile learningProfile; // nullable -- see DecisionValidator

    // Memory (Phase 2, Chapter 4)
    private final MemoryContext memoryContext; // nullable -- see DecisionValidator

    // Knowledge Graph
    private final KnowledgeGraphSummary knowledgeGraph;

    // Behavior Timeline (most recent entries first, per TimelineService convention)
    private final List<TimelineDTO> behaviorTimeline;

    // Derived learning signals -- named per the chapter brief, sourced from
    // StudentLearningProfile where possible; see field-by-field mapping in
    // DecisionContextAssembler's javadoc for exactly which profile field
    // (or composite of fields) each of these reads from.
    private final Double learningVelocity;
    private final Double retentionScore;
    private final Double confidenceGrowth;
    private final Double reasoningGrowth;
    private final Double hintDependency;      // normalized 0-1, see Assembler
    private final Double improvementIndex;    // composite, see Assembler
    private final Double masteryTrend;
    private final Double consistencyScore;    // == persistenceScore
    private final Double studyFrequency;

    // Feature Summary (Phase 2, Priority 1 Feature Store -- the vector actually used for `prediction`)
    private final Map<String, Double> featureSummary;

    // Timestamps / free-form session metadata (e.g. correlation ids)
    private final LocalDateTime currentTimestamp;
    private final Map<String, Object> sessionMetadata;

    DecisionContext(Builder b) {
        this.metadata = b.metadata;
        this.studentId = b.studentId;
        this.session = b.session;
        this.currentConcept = b.currentConcept;
        this.currentDifficulty = b.currentDifficulty;
        this.prediction = b.prediction;
        this.predictionConfidence = b.predictionConfidence;
        this.explanation = b.explanation;
        this.learningProfile = b.learningProfile;
        this.memoryContext = b.memoryContext;
        this.knowledgeGraph = b.knowledgeGraph;
        this.behaviorTimeline = b.behaviorTimeline == null ? List.of() : List.copyOf(b.behaviorTimeline);
        this.learningVelocity = b.learningVelocity;
        this.retentionScore = b.retentionScore;
        this.confidenceGrowth = b.confidenceGrowth;
        this.reasoningGrowth = b.reasoningGrowth;
        this.hintDependency = b.hintDependency;
        this.improvementIndex = b.improvementIndex;
        this.masteryTrend = b.masteryTrend;
        this.consistencyScore = b.consistencyScore;
        this.studyFrequency = b.studyFrequency;
        this.featureSummary = b.featureSummary == null
                ? Collections.emptyMap() : Collections.unmodifiableMap(Map.copyOf(b.featureSummary));
        this.currentTimestamp = b.currentTimestamp == null ? LocalDateTime.now() : b.currentTimestamp;
        this.sessionMetadata = b.sessionMetadata == null
                ? Collections.emptyMap() : Collections.unmodifiableMap(Map.copyOf(b.sessionMetadata));
    }

    public DecisionContextMetadata getMetadata() { return metadata; }
    public Long getStudentId() { return studentId; }
    public SessionSnapshot getSession() { return session; }
    public Concept getCurrentConcept() { return currentConcept; }
    public String getCurrentDifficulty() { return currentDifficulty; }
    public PredictionResponse getPrediction() { return prediction; }
    public double getPredictionConfidence() { return predictionConfidence; }
    public ExplainabilityRecord getExplanation() { return explanation; }
    public StudentLearningProfile getLearningProfile() { return learningProfile; }
    public MemoryContext getMemoryContext() { return memoryContext; }
    public KnowledgeGraphSummary getKnowledgeGraph() { return knowledgeGraph; }
    public List<TimelineDTO> getBehaviorTimeline() { return behaviorTimeline; }
    public Double getLearningVelocity() { return learningVelocity; }
    public Double getRetentionScore() { return retentionScore; }
    public Double getConfidenceGrowth() { return confidenceGrowth; }
    public Double getReasoningGrowth() { return reasoningGrowth; }
    public Double getHintDependency() { return hintDependency; }
    public Double getImprovementIndex() { return improvementIndex; }
    public Double getMasteryTrend() { return masteryTrend; }
    public Double getConsistencyScore() { return consistencyScore; }
    public Double getStudyFrequency() { return studyFrequency; }
    public Map<String, Double> getFeatureSummary() { return featureSummary; }
    public LocalDateTime getCurrentTimestamp() { return currentTimestamp; }
    public Map<String, Object> getSessionMetadata() { return sessionMetadata; }

    /** Package-private mutable builder -- only {@link DecisionContextFactory} is meant to use this. */
    static final class Builder {
        DecisionContextMetadata metadata;
        Long studentId;
        SessionSnapshot session;
        Concept currentConcept;
        String currentDifficulty;
        PredictionResponse prediction;
        double predictionConfidence;
        ExplainabilityRecord explanation;
        StudentLearningProfile learningProfile;
        MemoryContext memoryContext;
        KnowledgeGraphSummary knowledgeGraph;
        List<TimelineDTO> behaviorTimeline;
        Double learningVelocity;
        Double retentionScore;
        Double confidenceGrowth;
        Double reasoningGrowth;
        Double hintDependency;
        Double improvementIndex;
        Double masteryTrend;
        Double consistencyScore;
        Double studyFrequency;
        Map<String, Double> featureSummary;
        LocalDateTime currentTimestamp;
        Map<String, Object> sessionMetadata;

        DecisionContext build() { return new DecisionContext(this); }
    }
}
