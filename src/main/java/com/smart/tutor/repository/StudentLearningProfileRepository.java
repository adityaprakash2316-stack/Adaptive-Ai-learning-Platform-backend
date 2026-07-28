package com.smart.tutor.repository;

import com.smart.tutor.model.StudentLearningProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentLearningProfileRepository extends JpaRepository<StudentLearningProfile, Long> {
    Optional<StudentLearningProfile> findByStudentId(Long studentId);
}
