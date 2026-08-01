package com.smart.tutor.repository;

import com.smart.tutor.model.FeatureStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeatureStoreRepository extends JpaRepository<FeatureStore, Long> {

    List<FeatureStore> findByStudentIdOrderByCreatedAtAsc(Long studentId);

    List<FeatureStore> findBySessionIdOrderByCreatedAtAsc(Long sessionId);

    /**
     * Same as {@link #findByStudentIdOrderByCreatedAtAsc} / {@link #findBySessionIdOrderByCreatedAtAsc},
     * but scoped to one {@code featureVersion}. feature_store is shared by more than one writer with
     * genuinely different schemas -- e.g. {@code service.feature.FeatureStoreService} writes the
     * 11-key ML vocabulary FeatureSchema/PredictionValidator expect under version {@code "v1"}
     * (FeatureSchema.SCHEMA_VERSION), while {@code adaptation.FeatureStoreUpdater} writes an
     * unrelated 5-key summary (overallSessionPerformance, accuracyValue, ...) under
     * {@code "adaptation-v1"} for its own purposes. The unscoped finders above return whichever row
     * is newest *regardless of which writer produced it*, so any caller that needs specifically the
     * ML feature vector (e.g. DecisionContextController#latestFeatureVector, which hands the result
     * straight to PredictionService) must filter by version, or it can silently pick up the wrong
     * writer's row the moment the two writers' timestamps interleave.
     */
    List<FeatureStore> findByStudentIdAndFeatureVersionOrderByCreatedAtAsc(Long studentId, String featureVersion);

    List<FeatureStore> findBySessionIdAndFeatureVersionOrderByCreatedAtAsc(Long sessionId, String featureVersion);

    Optional<FeatureStore> findFirstByBehaviorIdAndFeatureVersion(Long behaviorId, String featureVersion);

    List<FeatureStore> findByFeatureVersion(String featureVersion);

    long countByStudentId(Long studentId);

    long countByFeatureVersion(String featureVersion);
}