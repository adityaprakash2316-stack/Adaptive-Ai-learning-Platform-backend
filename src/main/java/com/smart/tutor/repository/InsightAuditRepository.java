package com.smart.tutor.repository;

import com.smart.tutor.model.InsightAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsightAuditRepository extends JpaRepository<InsightAudit, Long> {

    List<InsightAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<InsightAudit> findTop50ByOrderByCreatedAtDesc();
}
