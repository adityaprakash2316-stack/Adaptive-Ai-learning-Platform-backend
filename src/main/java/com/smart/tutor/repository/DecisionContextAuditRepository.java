package com.smart.tutor.repository;

import com.smart.tutor.model.DecisionContextAuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionContextAuditRepository extends JpaRepository<DecisionContextAuditRecord, Long> {

    List<DecisionContextAuditRecord> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<DecisionContextAuditRecord> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<DecisionContextAuditRecord> findTop50ByOrderByCreatedAtDesc();
}
