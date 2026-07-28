package com.smart.tutor.repository;

import com.smart.tutor.model.AcademicAnalyticsSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcademicAnalyticsSnapshotRepository extends JpaRepository<AcademicAnalyticsSnapshot, Long> {

    List<AcademicAnalyticsSnapshot> findByScopeTypeAndScopeIdOrderByCreatedAtDesc(String scopeType, Long scopeId);

    List<AcademicAnalyticsSnapshot> findTop100ByOrderByCreatedAtDesc();
}
