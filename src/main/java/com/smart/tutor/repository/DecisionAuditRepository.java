package com.smart.tutor.repository;

import com.smart.tutor.model.DecisionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionAuditRepository extends JpaRepository<DecisionAudit, Long> {

    List<DecisionAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<DecisionAudit> findTop200ByOrderByCreatedAtDesc();
}
