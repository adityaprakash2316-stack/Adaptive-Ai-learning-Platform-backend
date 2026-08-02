package com.smart.tutor.repository;

import com.smart.tutor.model.StudentSubjectRelation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentSubjectRelationRepository extends JpaRepository<StudentSubjectRelation, Long> {
    List<StudentSubjectRelation> findByStudentId(Long studentId);

    Optional<StudentSubjectRelation> findByStudentIdAndSubjectIdAndRelationType(
            Long studentId, Long subjectId, StudentSubjectRelation.RelationType relationType);
}