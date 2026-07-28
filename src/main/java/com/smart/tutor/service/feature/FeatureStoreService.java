package com.smart.tutor.service.feature;

import com.smart.tutor.event.BehaviorEventPublisher;
import com.smart.tutor.event.FeatureStoreUpdatedEvent;
import com.smart.tutor.mapper.FeatureStoreMapper;
import com.smart.tutor.model.FeatureStore;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.FeatureStoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Feature Store Service (Phase 2, Priority 1).
 *
 * Bridges FeatureExtractorService's feature extraction pipeline to the
 * persistent FeatureStore table.
 *
 * Supports two workflows:
 *
 * 1. Legacy flow:
 *      StudentBehavior -> extract() -> save()
 *
 * 2. Optimized pipeline:
 *      StudentBehavior -> FeatureVector (already extracted)
 *                      -> save(behavior, vector)
 *
 * This avoids extracting the same feature vector twice when downstream
 * services (PredictionService, DecisionContextService, etc.) also need
 * the FeatureVector.
 */
@Service
public class FeatureStoreService {

    private final FeatureExtractorService extractorService;
    private final FeatureStoreRepository repository;
    private final FeatureStoreMapper mapper;
    private final BehaviorEventPublisher eventPublisher;

    public FeatureStoreService(
            FeatureExtractorService extractorService,
            FeatureStoreRepository repository,
            FeatureStoreMapper mapper,
            BehaviorEventPublisher eventPublisher) {

        this.extractorService = extractorService;
        this.repository = repository;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Existing API.
     *
     * Extracts the FeatureVector internally before saving.
     */
    @Transactional
    public FeatureStore save(StudentBehavior behavior) {

        FeatureVector vector = extractorService.extract(behavior);

        return save(behavior, vector);
    }

    /**
     * New optimized API.
     *
     * Uses an already extracted FeatureVector so callers can reuse the
     * same vector for PredictionService and DecisionContextService
     * without running feature extraction twice.
     */
    @Transactional
    public FeatureStore save(StudentBehavior behavior,
                             FeatureVector vector) {

        FeatureStore featureStore = upsert(behavior, vector);

        eventPublisher.publishFeatureStoreUpdated(
                new FeatureStoreUpdatedEvent(
                        behavior.getStudentId(),
                        1,
                        LocalDateTime.now()
                )
        );

        return featureStore;
    }

    /**
     * Extracts and persists an entire batch of StudentBehavior rows.
     */
    @Transactional
    public FeatureSnapshot saveBatch(List<StudentBehavior> behaviors,
                                     Long scopeStudentId) {

        int lowQualityCount = 0;
        double qualitySum = 0.0;

        for (StudentBehavior behavior : behaviors) {

            FeatureVector vector = extractorService.extract(behavior);

            upsert(behavior, vector);

            qualitySum += vector.qualityScore();

            if (vector.qualityScore() < 0.8) {
                lowQualityCount++;
            }
        }

        eventPublisher.publishFeatureStoreUpdated(
                new FeatureStoreUpdatedEvent(
                        scopeStudentId,
                        behaviors.size(),
                        LocalDateTime.now()
                )
        );

        double averageQuality =
                behaviors.isEmpty()
                        ? 0.0
                        : qualitySum / behaviors.size();

        return new FeatureSnapshot(
                LocalDateTime.now(),
                FeatureSchema.SCHEMA_VERSION,
                behaviors.size(),
                lowQualityCount,
                averageQuality
        );
    }

    public List<FeatureStore> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtAsc(studentId);
    }

    public List<FeatureStore> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    /**
     * Inserts or updates one FeatureStore row for the given
     * (behaviorId, featureVersion).
     */
    private FeatureStore upsert(StudentBehavior behavior,
                                FeatureVector vector) {

        FeatureStore row = repository
                .findFirstByBehaviorIdAndFeatureVersion(
                        behavior.getId(),
                        FeatureSchema.SCHEMA_VERSION
                )
                .orElseGet(FeatureStore::new);

        row.setStudentId(vector.studentId());
        row.setSessionId(behavior.getSessionId());
        row.setBehaviorId(vector.behaviorId());
        row.setFeatureVersion(FeatureSchema.SCHEMA_VERSION);
        row.setFeatureVectorJson(
                mapper.serialize(vector.features())
        );
        row.setQualityScore(vector.qualityScore());
        row.setFeatureCount(vector.features().size());

        if (row.getId() == null) {
            row.setCreatedAt(LocalDateTime.now());
        }

        return repository.save(row);
    }
}