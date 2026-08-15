package com.smart.tutor.repository;

import com.smart.tutor.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByStudentIdOrderByDueDateAsc(Long studentId);
}