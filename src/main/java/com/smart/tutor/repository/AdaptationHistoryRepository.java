package com.smart.tutor.repository;

import com.smart.tutor.model.AdaptationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AdaptationHistoryRepository extends JpaRepository<AdaptationHistory, Long> {

    List<AdaptationHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<AdaptationHistory> findByTutorSessionIdOrderByCreatedAtAsc(String tutorSessionId);

    List<AdaptationHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT h FROM AdaptationHistory h WHERE h.id = "
            + "(SELECT MAX(h2.id) FROM AdaptationHistory h2 WHERE h2.tutorSessionId = h.tutorSessionId)")
    List<AdaptationHistory> findLatestAdaptationPerSession();
}
