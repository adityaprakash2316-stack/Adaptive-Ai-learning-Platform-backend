package com.smart.tutor.repository;

import com.smart.tutor.model.ExplainabilityRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExplainabilityRecordRepository extends JpaRepository<ExplainabilityRecord, Long> {

    List<ExplainabilityRecord> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ExplainabilityRecord> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<ExplainabilityRecord> findByAgentNameOrderByCreatedAtDesc(String agentName);

    List<ExplainabilityRecord> findByOutcomeOrderByCreatedAtDesc(ExplainabilityRecord.Outcome outcome);
}
