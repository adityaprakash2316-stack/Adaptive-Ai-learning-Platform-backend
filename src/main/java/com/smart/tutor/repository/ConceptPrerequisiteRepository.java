package com.smart.tutor.repository;

import com.smart.tutor.model.ConceptPrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConceptPrerequisiteRepository extends JpaRepository<ConceptPrerequisite, Long> {
    List<ConceptPrerequisite> findByConceptId(Long conceptId);
    List<ConceptPrerequisite> findByPrerequisiteId(Long prerequisiteId);
}
