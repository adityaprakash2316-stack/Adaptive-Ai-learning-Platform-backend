package com.smart.tutor.controller;

import com.smart.tutor.dto.KnowledgeGraphDTO;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.ConceptPrerequisite;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.ConceptPrerequisiteRepository;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Whole-graph read for the student-facing knowledge graph visualization.
 * KnowledgeGraphService (existing) answers "what's the single weakest
 * upstream concept from here" for one target concept, which is what
 * DecisionEngine needs for redirect decisions -- this instead returns the
 * WHOLE graph (every concept, every prerequisite edge, this student's
 * mastery per concept) in one call, which is what a visualization needs and
 * which KnowledgeGraphService was never built to do. Kept as its own
 * controller/read path rather than extending KnowledgeGraphService itself,
 * so that class's contract (used by live decision-making) stays exactly as
 * it was.
 */
@RestController
@RequestMapping("/api/v1/knowledge-graph")
@CrossOrigin(origins = "*")
public class KnowledgeGraphController {

    private final ConceptRepository conceptRepository;
    private final ConceptPrerequisiteRepository prerequisiteRepository;
    private final StudentConceptMasteryRepository masteryRepository;

    public KnowledgeGraphController(ConceptRepository conceptRepository,
                                     ConceptPrerequisiteRepository prerequisiteRepository,
                                     StudentConceptMasteryRepository masteryRepository) {
        this.conceptRepository = conceptRepository;
        this.prerequisiteRepository = prerequisiteRepository;
        this.masteryRepository = masteryRepository;
    }

    @GetMapping("/{studentId}")
    public KnowledgeGraphDTO forStudent(@PathVariable Long studentId) {
        Map<Long, Double> masteryByConcept = masteryRepository.findByStudentId(studentId).stream()
                .collect(Collectors.toMap(StudentConceptMastery::getConceptId,
                        m -> m.getMasteryScore() != null ? m.getMasteryScore() : 0.0));

        List<KnowledgeGraphDTO.Node> nodes = conceptRepository.findAll().stream()
                .map(c -> new KnowledgeGraphDTO.Node(
                        c.getId(), c.getName(), c.getSubject(),
                        masteryByConcept.getOrDefault(c.getId(), 0.0)))
                .toList();

        List<KnowledgeGraphDTO.Edge> edges = prerequisiteRepository.findAll().stream()
                .map(e -> new KnowledgeGraphDTO.Edge(e.getConceptId(), e.getPrerequisiteId()))
                .toList();

        return new KnowledgeGraphDTO(nodes, edges);
    }
}