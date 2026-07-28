package com.smart.tutor.repository;

import com.smart.tutor.model.AnalyticsAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalyticsAuditRepository extends JpaRepository<AnalyticsAudit, Long> {

    List<AnalyticsAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<AnalyticsAudit> findTop50ByOrderByCreatedAtDesc();
}
