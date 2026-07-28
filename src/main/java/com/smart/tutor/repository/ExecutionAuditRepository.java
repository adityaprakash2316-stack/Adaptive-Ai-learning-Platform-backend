package com.smart.tutor.repository;

import com.smart.tutor.model.ExecutionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Execution Audit Repository (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Exposes exactly the three query shapes {@code ExecutionAuditService} (next batch) is
 * expected to be written against, backing {@code GET /api/v1/execution/audit} and its
 * student/session-scoped variants. Mirrors {@code PlanningAuditRepository} exactly.
 */
public interface ExecutionAuditRepository extends JpaRepository<ExecutionAudit, Long> {

    List<ExecutionAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ExecutionAudit> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<ExecutionAudit> findTop50ByOrderByCreatedAtDesc();
}
