package com.smart.tutor.repository;

import com.smart.tutor.model.ConversationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Conversation History Repository (Chapter 10B -- Conversation Engine).
 *
 * <p>Exposes exactly the query shapes {@code ConversationHistoryService} is written against:
 * two derived finders backing {@code GET /api/v1/conversation/history/{studentId}} and a
 * single-conversation chronological read, plus {@link #findLatestTurnPerConversation()} -- the
 * one row per {@code conversationId} with the highest {@code turnNumber} -- which feeds {@code
 * ConversationStatistics} (total conversations, average turn count, phase distribution) without
 * requiring a separate per-conversation summary table. Mirrors {@code TutorHistoryRepository}'s
 * exact pattern from Chapter 10A, adapted for a history table that is per-turn rather than
 * per-session.
 */
public interface ConversationHistoryRepository extends JpaRepository<ConversationHistory, Long> {

    List<ConversationHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ConversationHistory> findByConversationIdOrderByTurnNumberAsc(String conversationId);

    List<ConversationHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT h FROM ConversationHistory h WHERE h.turnNumber = "
            + "(SELECT MAX(h2.turnNumber) FROM ConversationHistory h2 WHERE h2.conversationId = h.conversationId)")
    List<ConversationHistory> findLatestTurnPerConversation();
}
