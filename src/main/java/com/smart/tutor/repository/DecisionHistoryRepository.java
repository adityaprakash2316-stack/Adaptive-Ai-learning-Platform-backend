package com.smart.tutor.repository;

import com.smart.tutor.model.DecisionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionHistoryRepository extends JpaRepository<DecisionHistory, Long> {

    List<DecisionHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<DecisionHistory> findTop200ByOrderByCreatedAtDesc();
}
