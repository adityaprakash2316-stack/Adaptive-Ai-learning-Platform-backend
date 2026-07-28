package com.smart.tutor.repository;

import com.smart.tutor.model.PlanningAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Planning Audit Repository (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Exposes exactly the three query shapes {@code PlanningAuditService} was written against,
 * backing {@code GET /api/v1/planning/audit} and its student/session-scoped variants. Mirrors
 * {@code StrategyAuditRepository} exactly.
 */
public interface PlanningAuditRepository extends JpaRepository<PlanningAudit, Long> {

    List<PlanningAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<PlanningAudit> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<PlanningAudit> findTop50ByOrderByCreatedAtDesc();
}
