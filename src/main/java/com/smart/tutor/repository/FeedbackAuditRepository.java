package com.smart.tutor.repository;

import com.smart.tutor.model.FeedbackAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Feedback Audit Repository (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Exposes exactly the three query shapes a future {@code FeedbackAuditService} (forward
 * dependency, not part of this batch -- see {@link FeedbackAudit}'s own class-level docs) is
 * expected to be written against, backing a future {@code GET /api/v1/feedback/audit} and its
 * student/session-scoped variants once that service and endpoint land. Mirrors {@code
 * InteractionAuditRepository} exactly from Chapter 10D.
 */
public interface FeedbackAuditRepository extends JpaRepository<FeedbackAudit, Long> {

    List<FeedbackAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<FeedbackAudit> findByTutorSessionIdOrderByCreatedAtDesc(String tutorSessionId);

    List<FeedbackAudit> findTop50ByOrderByCreatedAtDesc();
}
