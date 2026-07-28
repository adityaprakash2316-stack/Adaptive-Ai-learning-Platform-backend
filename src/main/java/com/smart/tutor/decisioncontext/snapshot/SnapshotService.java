package com.smart.tutor.decisioncontext.snapshot;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.version.ContextVersion;
import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.dto.memory.MemoryContext;
import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.prediction.PredictionResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Snapshot Service (Chapter 9A production hardening).
 *
 * The only writer of {@link DecisionContextSnapshot} rows -- turns a
 * {@link DecisionContext} into six plain-text/JSON summaries plus
 * identity fields, then hands the fully-populated (and thereafter
 * immutable) entity to {@link SnapshotRepository#save}. Mirrors {@code
 * DecisionContextAudit}'s "deliberately dumb, single-writer" shape:
 * every piece of "when do we snapshot" logic belongs in the
 * orchestrating pipeline, not here.
 *
 * Uses a private {@code ObjectMapper} field rather than constructor
 * injection, matching the existing convention in {@code
 * FeatureStoreMapper} / {@code QuizService} / {@code VectorStoreService}.
 */
@Service
public class SnapshotService {

    private final SnapshotRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SnapshotService(SnapshotRepository repository) {
        this.repository = repository;
    }

    /** Builds and persists one immutable snapshot of the given DecisionContext. Safe to call
     * repeatedly for the same DecisionContext instance -- each call produces a new snapshotId,
     * since a DecisionContext itself never changes but "when was this snapshotted" is still a
     * meaningful, separately-recorded fact. */
    public DecisionContextSnapshot createSnapshot(DecisionContext context, ContextVersion version) {
        String snapshotId = UUID.randomUUID().toString();
        String contextId = context.getMetadata() == null ? null : context.getMetadata().getContextId();
        Long sessionId = context.getSession() == null ? null : context.getSession().sessionId();

        DecisionContextSnapshot snapshot = DecisionContextSnapshot.of(
                snapshotId, contextId, context.getStudentId(), sessionId,
                predictionSummary(context.getPrediction()),
                explanationSummary(context.getExplanation()),
                learningProfileSummary(context.getLearningProfile()),
                memorySummary(context.getMemoryContext()),
                knowledgeGraphSummary(context.getKnowledgeGraph()),
                behaviorSummary(context.getBehaviorTimeline()),
                featureSummaryJson(context),
                version == null ? null : version.label());

        return repository.save(snapshot);
    }

    public Optional<DecisionContextSnapshot> findBySnapshotId(String snapshotId) {
        return repository.findBySnapshotId(snapshotId);
    }

    public List<DecisionContextSnapshot> findByContextId(String contextId) {
        return repository.findByContextId(contextId);
    }

    public List<DecisionContextSnapshot> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<DecisionContextSnapshot> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<DecisionContextSnapshot> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    private String predictionSummary(PredictionResponse prediction) {
        if (prediction == null) return "none";
        return "requestId=" + prediction.getRequestId()
                + ",mastery=" + prediction.getMastery()
                + ",confidence=" + prediction.getConfidence()
                + ",difficulty=" + prediction.getDifficulty()
                + ",fromCache=" + prediction.isFromCache();
    }

    private String explanationSummary(ExplainabilityRecord explanation) {
        if (explanation == null) return "none";
        return "id=" + explanation.getId() + ",agentName=" + explanation.getAgentName()
                + ",confidence=" + explanation.getConfidence();
    }

    private String learningProfileSummary(StudentLearningProfile profile) {
        if (profile == null) return "none";
        return "learningStyle=" + profile.getLearningStyle()
                + ",masteryTrend=" + profile.getMasteryTrend()
                + ",confidenceTrend=" + profile.getConfidenceTrend()
                + ",retentionScore=" + profile.getMemoryRetentionScore()
                + ",persistenceScore=" + profile.getPersistenceScore()
                + ",averageHintUsage=" + profile.getAverageHintUsage()
                + ",learningVelocity=" + profile.getLearningVelocity()
                + ",studyFrequency=" + profile.getStudyFrequency();
    }

    private String memorySummary(MemoryContext memory) {
        if (memory == null) return "none";
        return "present=true";
    }

    private String knowledgeGraphSummary(KnowledgeGraphSummary kg) {
        if (kg == null || isEmptyKnowledgeGraph(kg)) return "none";
        int pathSize = kg.recommendedStudyPath() == null ? 0 : kg.recommendedStudyPath().size();
        int unlockedSize = kg.unlockedOnMastery() == null ? 0 : kg.unlockedOnMastery().size();
        return "currentConceptId=" + kg.currentConceptId()
                + ",currentConceptName=" + kg.currentConceptName()
                + ",prerequisitesSatisfied=" + kg.prerequisitesSatisfied()
                + ",weakestUpstreamConceptId=" + (kg.weakestUpstreamConcept() == null ? null : kg.weakestUpstreamConcept().getId())
                + ",recommendedPathSize=" + pathSize
                + ",unlockedConceptCount=" + unlockedSize;
    }

    private boolean isEmptyKnowledgeGraph(KnowledgeGraphSummary kg) {
        return kg.currentConceptName() == null
                && kg.weakestUpstreamConcept() == null
                && (kg.recommendedStudyPath() == null || kg.recommendedStudyPath().isEmpty())
                && (kg.unlockedOnMastery() == null || kg.unlockedOnMastery().isEmpty());
    }

    private String behaviorSummary(List<TimelineDTO> timeline) {
        if (timeline == null || timeline.isEmpty()) return "none";
        return "entryCount=" + timeline.size();
    }

    private String featureSummaryJson(DecisionContext context) {
        try {
            return objectMapper.writeValueAsString(context.getFeatureSummary());
        } catch (Exception e) {
            return "{}";
        }
    }
}
