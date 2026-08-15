package com.smart.tutor.repository;

import com.smart.tutor.model.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    List<Assessment> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}