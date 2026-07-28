package com.smart.tutor.difficulty;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DifficultyAuditRepository extends JpaRepository<DifficultyAudit, Long> {

    List<DifficultyAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<DifficultyAudit> findTop50ByOrderByCreatedAtDesc();
}
