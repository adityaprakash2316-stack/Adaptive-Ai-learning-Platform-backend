package com.smart.tutor.repository;

import com.smart.tutor.model.AdaptationAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdaptationAuditRepository extends JpaRepository<AdaptationAudit, Long> {

    List<AdaptationAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<AdaptationAudit> findByTutorSessionIdOrderByCreatedAtDesc(String tutorSessionId);

    List<AdaptationAudit> findTop50ByOrderByCreatedAtDesc();
}
