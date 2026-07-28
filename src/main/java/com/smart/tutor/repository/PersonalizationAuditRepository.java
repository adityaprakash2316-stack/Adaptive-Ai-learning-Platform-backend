package com.smart.tutor.repository;

import com.smart.tutor.model.PersonalizationAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonalizationAuditRepository extends JpaRepository<PersonalizationAudit, Long> {

    List<PersonalizationAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<PersonalizationAudit> findTop50ByOrderByCreatedAtDesc();
}
