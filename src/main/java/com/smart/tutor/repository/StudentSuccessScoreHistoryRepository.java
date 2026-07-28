package com.smart.tutor.repository;

import com.smart.tutor.model.StudentSuccessScoreHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentSuccessScoreHistoryRepository extends JpaRepository<StudentSuccessScoreHistory, Long> {

    List<StudentSuccessScoreHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}
