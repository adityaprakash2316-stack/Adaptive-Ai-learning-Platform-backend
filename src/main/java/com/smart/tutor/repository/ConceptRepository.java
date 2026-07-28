package com.smart.tutor.repository;

import com.smart.tutor.model.Concept;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConceptRepository extends JpaRepository<Concept, Long> {
    Optional<Concept> findByName(String name);
    List<Concept> findBySubject(String subject);
}
