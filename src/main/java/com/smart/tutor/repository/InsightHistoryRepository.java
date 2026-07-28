package com.smart.tutor.repository;

import com.smart.tutor.model.InsightHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsightHistoryRepository extends JpaRepository<InsightHistory, Long> {

    List<InsightHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<InsightHistory> findTop50ByOrderByCreatedAtDesc();
}
