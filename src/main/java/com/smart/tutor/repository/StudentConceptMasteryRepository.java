package com.smart.tutor.repository;

import com.smart.tutor.model.StudentConceptMastery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentConceptMasteryRepository extends JpaRepository<StudentConceptMastery, Long> {
    Optional<StudentConceptMastery> findByStudentIdAndConceptId(Long studentId, Long conceptId);
    List<StudentConceptMastery> findByStudentId(Long studentId);
    List<StudentConceptMastery> findByStudentIdAndMasteryScoreLessThan(Long studentId, Double threshold);
}
