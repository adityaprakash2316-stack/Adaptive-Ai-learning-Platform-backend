package com.smart.tutor.repository;

import com.smart.tutor.model.CustomRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomRoadmapRepository extends JpaRepository<CustomRoadmap, Long> {
    List<CustomRoadmap> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}