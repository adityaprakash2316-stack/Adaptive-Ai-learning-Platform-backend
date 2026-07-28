package com.smart.tutor.repository;

import com.smart.tutor.model.TutorHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Tutor History Repository (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Exposes exactly the query shapes {@code TutorHistoryService} is written against: two
 * derived finders for {@code GET /api/v1/tutor/history/{studentId}}, one aggregate query feeding
 * {@code TutorStatistics} (average completion percentage), and one count-by-status query used to
 * build {@code TutorStatistics}' status distribution. Mirrors {@code
 * ExecutionHistoryRepository} exactly, aside from grouping by final status (a {@code String}
 * column) instead of by validity ({@code boolean}), since a {@code TutorSession} can end in more
 * than two terminal states in principle even though this chapter only ever writes {@code
 * COMPLETED} or {@code CANCELLED}.
 */
public interface TutorHistoryRepository extends JpaRepository<TutorHistory, Long> {

    List<TutorHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<TutorHistory> findTop50ByOrderByCreatedAtDesc();

    long countByFinalStatus(String finalStatus);

    @Query("SELECT AVG(h.completionPercentage) FROM TutorHistory h")
    Double averageCompletionPercentage();
}
