package com.smart.tutor.repository;

import com.smart.tutor.model.InteractionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Interaction Audit Repository (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Exposes exactly the three query shapes a future {@code InteractionAuditService} (forward
 * dependency, not part of this batch) is expected to be written against, backing a future {@code
 * GET /api/v1/interaction/audit} and its student/session-scoped variants once that service and
 * endpoint land. Mirrors {@code LessonAuditRepository} exactly.
 */
public interface InteractionAuditRepository extends JpaRepository<InteractionAudit, Long> {

    List<InteractionAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<InteractionAudit> findByTutorSessionIdOrderByCreatedAtDesc(String tutorSessionId);

    List<InteractionAudit> findTop50ByOrderByCreatedAtDesc();
}
