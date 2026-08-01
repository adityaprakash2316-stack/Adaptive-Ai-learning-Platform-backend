package com.smart.tutor.repository;

import com.smart.tutor.model.UploadedLearningMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UploadedLearningMaterialRepository extends JpaRepository<UploadedLearningMaterial, Long> {
    List<UploadedLearningMaterial> findByStudentIdOrderByUploadedAtDesc(Long studentId);
}