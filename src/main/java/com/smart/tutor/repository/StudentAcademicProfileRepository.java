package com.smart.tutor.repository;

import com.smart.tutor.model.StudentAcademicProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentAcademicProfileRepository extends JpaRepository<StudentAcademicProfile, Long> {
}