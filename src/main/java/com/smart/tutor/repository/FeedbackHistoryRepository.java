package com.smart.tutor.repository;
import com.smart.tutor.model.FeedbackHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
/**
 * Feedback History Repository (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Exposes exactly the query shapes {@code FeedbackHistoryService} is written against: two
 * derived finders backing {@code GET /api/v1/feedback/history/{studentId}} and a single-session
 * chronological read, plus {@link #findLatestFeedbackPerSession()} -- the one row per {@code
 * tutorSessionId} with the highest {@code id} -- which feeds {@code FeedbackStatistics} (total
 * feedback generated, average confidence, feedback-type distribution) without requiring a
 * separate per-session summary table. Mirrors {@code InteractionHistoryRepository}'s exact
 * pattern from Chapter 10D, adapted for a history table that is per-generated-feedback rather
 * than per-evaluated-response.
 */
public interface FeedbackHistoryRepository extends JpaRepository<FeedbackHistory, Long> {
    List<FeedbackHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<FeedbackHistory> findByTutorSessionIdOrderByCreatedAtAsc(String tutorSessionId);
    List<FeedbackHistory> findTop50ByOrderByCreatedAtDesc();
    @Query("SELECT h FROM FeedbackHistory h WHERE h.id = "
            + "(SELECT MAX(h2.id) FROM FeedbackHistory h2 WHERE h2.tutorSessionId = h.tutorSessionId)")
    List<FeedbackHistory> findLatestFeedbackPerSession();
}
