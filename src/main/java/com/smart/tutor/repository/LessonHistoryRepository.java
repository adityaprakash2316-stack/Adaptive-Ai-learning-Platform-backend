package com.smart.tutor.repository;

import com.smart.tutor.model.LessonHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Lesson History Repository (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Exposes exactly the query shapes {@code LessonHistoryService} is written against: two
 * derived finders backing {@code GET /api/v1/lesson/history/{studentId}} and a single-lesson
 * chronological read, plus {@link #findLatestDeliveryPerLesson()} -- the one row per {@code
 * lessonId} with the highest {@code deliveryNumber} -- which feeds {@code LessonStatistics}
 * (total lessons, average delivery count, type distribution) without requiring a separate
 * per-lesson summary table. Mirrors {@code ConversationHistoryRepository}'s exact pattern from
 * Chapter 10B, adapted for a history table that is per-delivery rather than per-conversation-turn.
 */
public interface LessonHistoryRepository extends JpaRepository<LessonHistory, Long> {

    List<LessonHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<LessonHistory> findByLessonIdOrderByDeliveryNumberAsc(String lessonId);

    List<LessonHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT h FROM LessonHistory h WHERE h.deliveryNumber = "
            + "(SELECT MAX(h2.deliveryNumber) FROM LessonHistory h2 WHERE h2.lessonId = h.lessonId)")
    List<LessonHistory> findLatestDeliveryPerLesson();
}
