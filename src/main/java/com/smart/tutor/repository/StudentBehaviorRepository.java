package com.smart.tutor.repository;

import com.smart.tutor.model.StudentBehavior;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StudentBehaviorRepository extends JpaRepository<StudentBehavior, Long> {

    List<StudentBehavior> findByStudentIdOrderByTimestampAsc(Long studentId);

    List<StudentBehavior> findBySessionIdOrderByTimestampAsc(Long sessionId);

    List<StudentBehavior> findByConceptId(Long conceptId);

    List<StudentBehavior> findByStudentIdAndConceptIdOrderByTimestampAsc(Long studentId, Long conceptId);

    List<StudentBehavior> findBySource(String source);

    List<StudentBehavior> findByBehaviorPrediction(String behaviorPrediction);

    // Dedup guard for Module 10 -- is there already a row for this exact
    // (session, source, concept) combination in the last few seconds? Used
    // to catch a double-fire of the same event rather than silently
    // accumulating duplicate training rows.
    @Query("""
            select b from StudentBehavior b
            where b.sessionId = :sessionId and b.source = :source
              and (:conceptId is null or b.conceptId = :conceptId)
              and b.timestamp >= :since
            order by b.timestamp desc
            """)
    List<StudentBehavior> findRecentDuplicateCandidates(@Param("sessionId") Long sessionId,
                                                         @Param("source") String source,
                                                         @Param("conceptId") Long conceptId,
                                                         @Param("since") LocalDateTime since);

    Optional<StudentBehavior> findFirstByStudentIdOrderByTimestampDesc(Long studentId);

    long countByStudentId(Long studentId);

    long countBySource(String source);

    long countByBehaviorPrediction(String behaviorPrediction);
}
