package com.smart.tutor.repository;

import com.smart.tutor.model.ReasoningAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReasoningAuditRepository extends JpaRepository<ReasoningAudit, Long> {

    List<ReasoningAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ReasoningAudit> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<ReasoningAudit> findTop50ByOrderByCreatedAtDesc();
}
