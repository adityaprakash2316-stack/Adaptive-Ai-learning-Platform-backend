package com.smart.tutor.repository;

import com.smart.tutor.model.FeatureStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeatureStoreRepository extends JpaRepository<FeatureStore, Long> {

    List<FeatureStore> findByStudentIdOrderByCreatedAtAsc(Long studentId);

    List<FeatureStore> findBySessionIdOrderByCreatedAtAsc(Long sessionId);

    Optional<FeatureStore> findFirstByBehaviorIdAndFeatureVersion(Long behaviorId, String featureVersion);

    List<FeatureStore> findByFeatureVersion(String featureVersion);

    long countByStudentId(Long studentId);

    long countByFeatureVersion(String featureVersion);
}
