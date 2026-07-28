package com.smart.tutor.repository;

import com.smart.tutor.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByClassroomId(Long classroomId);

    List<Enrollment> findByStudentId(Long studentId);
}
