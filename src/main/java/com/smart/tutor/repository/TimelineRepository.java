package com.smart.tutor.repository;

import com.smart.tutor.model.TimelineEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimelineRepository extends JpaRepository<TimelineEvent, Long> {

    List<TimelineEvent> findByStudentIdOrderByTimestampDesc(Long studentId);

    List<TimelineEvent> findByStudentIdAndEventTypeOrderByTimestampDesc(Long studentId, String eventType);

    List<TimelineEvent> findBySessionIdOrderByTimestampAsc(Long sessionId);

    long countByStudentId(Long studentId);
}
