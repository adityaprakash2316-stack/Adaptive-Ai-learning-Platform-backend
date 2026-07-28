package com.smart.tutor.memory;

import com.smart.tutor.memory.model.MemoryEventType;
import com.smart.tutor.memory.model.MemoryStatus;
import com.smart.tutor.memory.model.StudentMemoryEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StudentMemoryRepository extends JpaRepository<StudentMemoryEntry, Long> {

    long countByStudentId(Long studentId);

    Page<StudentMemoryEntry> findByStudentIdAndStatusOrderByCreatedAtDesc(
            Long studentId, MemoryStatus status, Pageable pageable);

    List<StudentMemoryEntry> findByStudentIdAndEventTypeAndStatusOrderByCreatedAtDesc(
            Long studentId, MemoryEventType eventType, MemoryStatus status);

    long countByStudentIdAndStatus(Long studentId, MemoryStatus status);

    long countByStudentIdAndCreatedAtAfter(Long studentId, LocalDateTime since);

    Optional<StudentMemoryEntry> findFirstByStudentIdOrderByCreatedAtAsc(Long studentId);

    Optional<StudentMemoryEntry> findFirstByStudentIdOrderByCreatedAtDesc(Long studentId);

    @Query("""
            select m from StudentMemoryEntry m
            where m.studentId = :studentId
              and m.status = com.smart.tutor.memory.model.MemoryStatus.ACTIVE
              and (:conceptId is null or m.conceptId = :conceptId)
              and (:keyword is null or lower(m.summary) like lower(concat('%', :keyword, '%')))
            order by m.createdAt desc
            """)
    Page<StudentMemoryEntry> search(@Param("studentId") Long studentId,
                                     @Param("conceptId") Long conceptId,
                                     @Param("keyword") String keyword,
                                     Pageable pageable);

    @Query("""
            select m.conceptId as conceptId, m.eventType as eventType, count(m) as entryCount
            from StudentMemoryEntry m
            where m.studentId = :studentId
              and m.status = com.smart.tutor.memory.model.MemoryStatus.ACTIVE
              and m.conceptId is not null
            group by m.conceptId, m.eventType
            having count(m) > 1
            """)
    List<ConsolidationGroup> findConsolidationGroups(@Param("studentId") Long studentId);

    List<StudentMemoryEntry> findByStudentIdAndConceptIdAndEventTypeAndStatusOrderByCreatedAtDesc(
            Long studentId, Long conceptId, MemoryEventType eventType, MemoryStatus status);

    List<StudentMemoryEntry> findByStudentIdAndStatusAndCreatedAtBefore(
            Long studentId, MemoryStatus status, LocalDateTime cutoff);

    @Query("""
            select m.eventType as eventType, count(m) as entryCount
            from StudentMemoryEntry m
            where m.studentId = :studentId and m.status = com.smart.tutor.memory.model.MemoryStatus.ACTIVE
            group by m.eventType
            """)
    List<EventTypeCount> countActiveByEventType(@Param("studentId") Long studentId);

    interface ConsolidationGroup {
        Long getConceptId();
        MemoryEventType getEventType();
        long getEntryCount();
    }

    interface EventTypeCount {
        MemoryEventType getEventType();
        long getEntryCount();
    }
}

