package com.smart.tutor.repository;

import com.smart.tutor.model.TutoringMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TutoringMessageRepository extends JpaRepository<TutoringMessage, Long> {
    List<TutoringMessage> findBySessionIdOrderByTimestampAsc(Long sessionId);

    @Query("""
        SELECT m FROM TutoringMessage m
        WHERE m.sessionId IN :sessionIds
        AND m.misconception IS NOT NULL
        ORDER BY m.timestamp DESC
        """)
    List<TutoringMessage> findRecentMisconceptions(@Param("sessionIds") List<Long> sessionIds, Pageable pageable);
}
