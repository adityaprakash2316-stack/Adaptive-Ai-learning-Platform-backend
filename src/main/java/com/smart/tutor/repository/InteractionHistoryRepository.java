package com.smart.tutor.repository;

import com.smart.tutor.model.InteractionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Interaction History Repository (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Exposes exactly the query shapes {@code InteractionHistoryService} is written against: two
 * derived finders backing {@code GET /api/v1/interaction/history/{studentId}} and a
 * single-session chronological read, plus {@link #findLatestInteractionPerSession()} -- the one
 * row per {@code tutorSessionId} with the highest {@code interactionNumber} -- which feeds {@code
 * InteractionStatistics} (total interactions, average score, correctness distribution) without
 * requiring a separate per-session summary table. Mirrors {@code
 * ConversationHistoryRepository}'s exact pattern from Chapter 10B, adapted for a history table
 * that is per-evaluated-response rather than per-conversation-turn.
 */
public interface InteractionHistoryRepository extends JpaRepository<InteractionHistory, Long> {

    List<InteractionHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<InteractionHistory> findByTutorSessionIdOrderByInteractionNumberAsc(String tutorSessionId);

    List<InteractionHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT h FROM InteractionHistory h WHERE h.interactionNumber = "
            + "(SELECT MAX(h2.interactionNumber) FROM InteractionHistory h2 "
            + "WHERE h2.tutorSessionId = h.tutorSessionId)")
    List<InteractionHistory> findLatestInteractionPerSession();
}
