package com.smart.tutor.repository;

import com.smart.tutor.model.TutorAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Tutor Audit Repository (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Exposes exactly the three query shapes {@code TutorAuditService} (forward dependency, next
 * batch) is expected to be written against, backing {@code GET /api/v1/tutor/audit} and its
 * student/session-scoped variants once that service and endpoint land. Mirrors {@code
 * ExecutionAuditRepository} exactly.
 */
public interface TutorAuditRepository extends JpaRepository<TutorAudit, Long> {

    List<TutorAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<TutorAudit> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<TutorAudit> findTop50ByOrderByCreatedAtDesc();
}
