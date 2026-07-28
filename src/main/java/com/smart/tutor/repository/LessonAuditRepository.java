package com.smart.tutor.repository;

import com.smart.tutor.model.LessonAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Lesson Audit Repository (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Exposes exactly the three query shapes a future {@code LessonAuditService} (forward
 * dependency, not part of this batch) is expected to be written against, backing a future {@code
 * GET /api/v1/lesson/audit} and its student/session-scoped variants once that service and
 * endpoint land. Mirrors {@code ConversationAuditRepository} exactly.
 */
public interface LessonAuditRepository extends JpaRepository<LessonAudit, Long> {

    List<LessonAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<LessonAudit> findByTutorSessionIdOrderByCreatedAtDesc(String tutorSessionId);

    List<LessonAudit> findTop50ByOrderByCreatedAtDesc();
}
