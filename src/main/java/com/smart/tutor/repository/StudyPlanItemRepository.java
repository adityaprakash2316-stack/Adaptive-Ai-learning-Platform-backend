package com.smart.tutor.repository;

import com.smart.tutor.model.StudyPlanItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyPlanItemRepository extends JpaRepository<StudyPlanItem, Long> {

    List<StudyPlanItem> findByStudentIdOrderByCreatedAtAsc(Long studentId);
}