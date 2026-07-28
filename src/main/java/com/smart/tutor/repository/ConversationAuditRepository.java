package com.smart.tutor.repository;

import com.smart.tutor.model.ConversationAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Conversation Audit Repository (Chapter 10B -- Conversation Engine).
 *
 * <p>Exposes exactly the three query shapes {@code ConversationAuditService} (forward dependency,
 * not part of this batch) is expected to be written against, backing {@code GET
 * /api/v1/conversation/audit} and its student/session-scoped variants once that service and
 * endpoint land. Mirrors {@code TutorAuditRepository} exactly.
 */
public interface ConversationAuditRepository extends JpaRepository<ConversationAudit, Long> {

    List<ConversationAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ConversationAudit> findByTutorSessionIdOrderByCreatedAtDesc(String tutorSessionId);

    List<ConversationAudit> findTop50ByOrderByCreatedAtDesc();
}
