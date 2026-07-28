package com.smart.tutor.repository;

import com.smart.tutor.model.ReflectionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReflectionAuditRepository extends JpaRepository<ReflectionAudit, Long> {

    List<ReflectionAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ReflectionAudit> findTop50ByOrderByCreatedAtDesc();
}
