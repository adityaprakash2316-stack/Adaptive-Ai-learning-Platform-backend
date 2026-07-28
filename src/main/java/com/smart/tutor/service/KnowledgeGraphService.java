package com.smart.tutor.service;

import com.smart.tutor.model.Concept;
import com.smart.tutor.model.ConceptPrerequisite;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.ConceptPrerequisiteRepository;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Deque;

@Service
public class KnowledgeGraphService {

    private static final double MASTERY_THRESHOLD = 0.6;

    private final ConceptRepository conceptRepository;
    private final ConceptPrerequisiteRepository prerequisiteRepository;
    private final StudentConceptMasteryRepository masteryRepository;

    public KnowledgeGraphService(ConceptRepository conceptRepository,
                                  ConceptPrerequisiteRepository prerequisiteRepository,
                                  StudentConceptMasteryRepository masteryRepository) {
        this.conceptRepository = conceptRepository;
        this.prerequisiteRepository = prerequisiteRepository;
        this.masteryRepository = masteryRepository;
    }

    public List<Concept> getDirectPrerequisites(Long conceptId) {
        return prerequisiteRepository.findByConceptId(conceptId).stream()
                .map(ConceptPrerequisite::getPrerequisiteId)
                .map(conceptRepository::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    /**
     * Walks the prerequisite graph upward (BFS) starting from the target concept,
     * and returns the first prerequisite the student has not mastered.
     * This is what powers "redirect the student to the weak upstream concept" logic.
     */
    public Optional<Concept> findWeakestUpstreamConcept(Long studentId, Long conceptId) {
        Deque<Long> queue = new ArrayDeque<>();
        queue.add(conceptId);

        while (!queue.isEmpty()) {
            Long currentId = queue.poll();
            List<ConceptPrerequisite> edges = prerequisiteRepository.findByConceptId(currentId);

            for (ConceptPrerequisite edge : edges) {
                Long prereqId = edge.getPrerequisiteId();
                double mastery = masteryRepository.findByStudentIdAndConceptId(studentId, prereqId)
                        .map(StudentConceptMastery::getMasteryScore)
                        .orElse(0.0);

                if (mastery < MASTERY_THRESHOLD) {
                    return conceptRepository.findById(prereqId);
                }
                queue.add(prereqId); // keep walking up the chain
            }
        }
        return Optional.empty();
    }

    public boolean prerequisitesSatisfied(Long studentId, Long conceptId) {
        return findWeakestUpstreamConcept(studentId, conceptId).isEmpty();
    }

    /**
     * Walks upward from conceptId collecting every prerequisite the student
     * hasn't mastered yet, ordered weakest/most-foundational first. This is
     * the backend's authoritative recommended study path -- the LLM only
     * explains it in natural language, it doesn't compute it.
     */
    public List<Concept> buildRecommendedPath(Long studentId, Long conceptId) {
        List<Concept> path = new java.util.ArrayList<>();
        Deque<Long> queue = new ArrayDeque<>();
        queue.add(conceptId);
        java.util.Set<Long> visited = new java.util.HashSet<>();

        while (!queue.isEmpty()) {
            Long currentId = queue.poll();
            if (!visited.add(currentId)) continue;

            for (ConceptPrerequisite edge : prerequisiteRepository.findByConceptId(currentId)) {
                Long prereqId = edge.getPrerequisiteId();
                double mastery = masteryRepository.findByStudentIdAndConceptId(studentId, prereqId)
                        .map(StudentConceptMastery::getMasteryScore)
                        .orElse(0.0);
                if (mastery < MASTERY_THRESHOLD) {
                    conceptRepository.findById(prereqId).ifPresent(path::add);
                }
                queue.add(prereqId);
            }
        }
        java.util.Collections.reverse(path); // most-foundational first
        return path;
    }

    /** Concepts that become available once `masteredConceptId` is mastered (all their prereqs satisfied). */
    public List<Concept> findUnlockedConcepts(Long studentId, Long masteredConceptId) {
        List<Concept> unlocked = new java.util.ArrayList<>();
        for (ConceptPrerequisite edge : prerequisiteRepository.findByPrerequisiteId(masteredConceptId)) {
            Long dependentConceptId = edge.getConceptId();
            if (prerequisitesSatisfied(studentId, dependentConceptId)) {
                conceptRepository.findById(dependentConceptId).ifPresent(unlocked::add);
            }
        }
        return unlocked;
    }
}
