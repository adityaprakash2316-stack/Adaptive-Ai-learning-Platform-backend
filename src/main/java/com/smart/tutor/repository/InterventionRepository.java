package com.smart.tutor.repository;

import com.smart.tutor.model.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {

    List<Intervention> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<Intervention> findByStudentIdAndTriggerCategoryAndStatusIn(Long studentId, String triggerCategory,
                                                                     List<String> statuses);
}
