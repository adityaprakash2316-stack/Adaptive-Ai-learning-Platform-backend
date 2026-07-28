package com.smart.tutor.learningpath;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningPathAuditRepository extends JpaRepository<LearningPathAudit, Long> {

    List<LearningPathAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<LearningPathAudit> findTop50ByOrderByCreatedAtDesc();
}
