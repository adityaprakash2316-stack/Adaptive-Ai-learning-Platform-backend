package com.smart.tutor.decisioncontext;

import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.dto.memory.MemoryContext;
import com.smart.tutor.mapper.FeatureStoreMapper;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.model.FeatureStore;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.FeatureStoreRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutoringSessionRepository;
import com.smart.tutor.service.KnowledgeGraphService;
import com.smart.tutor.service.explainability.ExplainabilityService;
import com.smart.tutor.service.feature.FeatureSchema;
import com.smart.tutor.service.memory.MemoryManager;
import com.smart.tutor.service.timeline.TimelineService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Decision Context Builder (Chapter 9A).
 *
 * "Responsible ONLY for collecting information" -- per the chapter
 * brief, this class never performs decision logic, never branches on
 * what it finds, and never chooses one thing over another beyond a plain
 * null-safe default. It calls, in the order the chapter brief lists them:
 * Learning Profile, Memory Manager, (a pre-computed) Prediction +
 * Explanation, Knowledge Graph, Behavior Timeline, Feature Store, and the
 * current Session -- and hands everything to {@link
 * DecisionContextAssembler} as a plain {@link RawMaterials} bag.
 *
 * Deliberately does NOT call PredictionService or ExplainabilityService's
 * `explain()` itself to produce a fresh prediction/explanation --
 * mirrors ml-engine's own ExplainabilityService.explain() design choice
 * (see that class's docstring): a caller that already has a
 * PredictionResponse (Chapter 7's TutoringService/DecisionEngine
 * call site, or this chapter's own controller after calling
 * PredictionService itself) passes it in explicitly, so this Builder
 * never silently triggers a new ML call, retry, or cache write as a
 * side effect of merely "collecting information for later."
 */
@Service
public class DecisionContextBuilder {

    private static final int BEHAVIOR_TIMELINE_LIMIT = 10;

    private final StudentLearningProfileRepository learningProfileRepository;
    private final MemoryManager memoryManager;
    private final KnowledgeGraphService knowledgeGraphService;
    private final TimelineService timelineService;
    private final ExplainabilityService explainabilityService;
    private final FeatureStoreRepository featureStoreRepository;
    private final FeatureStoreMapper featureStoreMapper;
    private final TutoringSessionRepository sessionRepository;
    private final ConceptRepository conceptRepository;

    public DecisionContextBuilder(StudentLearningProfileRepository learningProfileRepository,
                                   MemoryManager memoryManager,
                                   KnowledgeGraphService knowledgeGraphService,
                                   TimelineService timelineService,
                                   ExplainabilityService explainabilityService,
                                   FeatureStoreRepository featureStoreRepository,
                                   FeatureStoreMapper featureStoreMapper,
                                   TutoringSessionRepository sessionRepository,
                                   ConceptRepository conceptRepository) {
        this.learningProfileRepository = learningProfileRepository;
        this.memoryManager = memoryManager;
        this.knowledgeGraphService = knowledgeGraphService;
        this.timelineService = timelineService;
        this.explainabilityService = explainabilityService;
        this.featureStoreRepository = featureStoreRepository;
        this.featureStoreMapper = featureStoreMapper;
        this.sessionRepository = sessionRepository;
        this.conceptRepository = conceptRepository;
    }

    /**
     * Gathers every input for one student, optionally scoped to a live
     * session. {@code prediction} is required (Chapter 9B needs a
     * prediction to reason about); everything else this method collects
     * degrades to null/empty rather than throwing when missing --
     * {@link DecisionValidator} is where "missing X" becomes a finding,
     * not here.
     */
    public RawMaterials gather(Long studentId, Long sessionId, PredictionResponse prediction) {
        TutoringSession session = sessionId == null ? null : sessionRepository.findById(sessionId).orElse(null);
        SessionSnapshot sessionSnapshot = SessionSnapshot.of(session);

        Long conceptId = session != null ? session.getConceptId() : null;
        Concept currentConcept = conceptId == null ? null : conceptRepository.findById(conceptId).orElse(null);

        StudentLearningProfile learningProfile = learningProfileRepository.findByStudentId(studentId).orElse(null);

        MemoryContext memoryContext = session != null
                ? memoryManager.loadForSession(session)
                : (conceptId != null ? memoryManager.load(studentId, conceptId) : null);

        KnowledgeGraphSummary knowledgeGraph = conceptId == null
                ? KnowledgeGraphSummary.empty(null)
                : buildKnowledgeGraphSummary(studentId, conceptId, currentConcept);

        List<TimelineDTO> behaviorTimeline = sessionId != null
                ? limit(timelineService.forSession(sessionId), BEHAVIOR_TIMELINE_LIMIT)
                : limit(timelineService.forStudent(studentId), BEHAVIOR_TIMELINE_LIMIT);

        ExplainabilityRecord explanation = latestExplanation(studentId, sessionId);

        Map<String, Double> featureSummary = latestFeatureSummary(studentId, sessionId);

        Map<String, Object> sessionMetadata = prediction == null
                ? Map.of()
                : Map.of("predictionRequestId", prediction.getRequestId(), "predictionFromCache", prediction.isFromCache());

        return new RawMaterials(studentId, sessionSnapshot, currentConcept, prediction, explanation,
                learningProfile, memoryContext, knowledgeGraph, behaviorTimeline, featureSummary, sessionMetadata);
    }

    private KnowledgeGraphSummary buildKnowledgeGraphSummary(Long studentId, Long conceptId, Concept currentConcept) {
        boolean satisfied = knowledgeGraphService.prerequisitesSatisfied(studentId, conceptId);
        Concept weakestUpstream = knowledgeGraphService.findWeakestUpstreamConcept(studentId, conceptId).orElse(null);
        List<Concept> recommendedPath = knowledgeGraphService.buildRecommendedPath(studentId, conceptId);
        List<Concept> unlocked = knowledgeGraphService.findUnlockedConcepts(studentId, conceptId);
        return new KnowledgeGraphSummary(conceptId, currentConcept == null ? null : currentConcept.getName(),
                satisfied, weakestUpstream, recommendedPath, unlocked);
    }

    /** Most recent explainability record for the session if there is one, else for the student overall. */
    private ExplainabilityRecord latestExplanation(Long studentId, Long sessionId) {
        List<ExplainabilityRecord> records = sessionId != null
                ? explainabilityService.forSession(sessionId)
                : explainabilityService.forStudent(studentId);
        return records.isEmpty() ? null : records.get(0);
    }

    /** Most recent Feature Store row for the session if there is one, else for the student overall.
     * Scoped to {@code FeatureSchema.SCHEMA_VERSION} -- see FeatureStoreRepository's javadoc on why
     * an unscoped "latest row" lookup can return a row from an unrelated writer (adaptation's
     * FeatureStoreUpdater) with a completely different, incompatible schema. */
    private Map<String, Double> latestFeatureSummary(Long studentId, Long sessionId) {
        List<FeatureStore> rows = sessionId != null
                ? featureStoreRepository.findBySessionIdAndFeatureVersionOrderByCreatedAtAsc(
                        sessionId, FeatureSchema.SCHEMA_VERSION)
                : featureStoreRepository.findByStudentIdAndFeatureVersionOrderByCreatedAtAsc(
                        studentId, FeatureSchema.SCHEMA_VERSION);
        if (rows.isEmpty()) return Map.of();
        FeatureStore latest = rows.get(rows.size() - 1);
        return featureStoreMapper.deserialize(latest.getFeatureVectorJson());
    }

    private <T> List<T> limit(List<T> list, int max) {
        return list.size() <= max ? list : list.subList(0, max);
    }
}