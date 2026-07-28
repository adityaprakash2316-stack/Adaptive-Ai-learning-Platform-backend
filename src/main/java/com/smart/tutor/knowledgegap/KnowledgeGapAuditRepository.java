package com.smart.tutor.knowledgegap;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeGapAuditRepository extends JpaRepository<KnowledgeGapAudit, Long> {

    List<KnowledgeGapAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<KnowledgeGapAudit> findTop50ByOrderByCreatedAtDesc();
}
