package com.smart.tutor.repository;

import com.smart.tutor.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByInstitutionId(Long institutionId);
}
