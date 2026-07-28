package com.smart.tutor.repository;

import com.smart.tutor.model.LearningDiagnosisAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Learning Diagnosis Audit Repository (Chapter 9C -- Learning Diagnosis
 * Engine).
 *
 * Mirrors {@code ReasoningAuditRepository}'s shape exactly: per-
 * student/session lookups plus a recent-rows window. No aggregate
 * queries here -- {@code LearningDiagnosisStatistics} is computed from
 * {@link com.smart.tutor.model.LearningDiagnosisHistory} only, the same
 * split {@code ReasoningStatistics} follows in Chapter 9B.
 */
public interface LearningDiagnosisAuditRepository extends JpaRepository<LearningDiagnosisAudit, Long> {

    List<LearningDiagnosisAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<LearningDiagnosisAudit> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<LearningDiagnosisAudit> findTop50ByOrderByCreatedAtDesc();
}
