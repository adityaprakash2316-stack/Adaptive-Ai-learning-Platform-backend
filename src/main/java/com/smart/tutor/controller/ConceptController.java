package com.smart.tutor.controller;

import com.smart.tutor.model.Concept;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.service.KnowledgeGraphService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/concepts")
@CrossOrigin(origins = "*")
public class ConceptController {

    private final ConceptRepository conceptRepository;
    private final KnowledgeGraphService knowledgeGraphService;

    public ConceptController(ConceptRepository conceptRepository, KnowledgeGraphService knowledgeGraphService) {
        this.conceptRepository = conceptRepository;
        this.knowledgeGraphService = knowledgeGraphService;
    }

    @GetMapping
    public List<Concept> listAll(@RequestParam(required = false) String subject) {
        return subject != null ? conceptRepository.findBySubject(subject) : conceptRepository.findAll();
    }

    @GetMapping("/{id}")
    public Concept getOne(@PathVariable Long id) {
        return conceptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown concept: " + id));
    }

    @GetMapping("/{id}/prerequisites")
    public List<Concept> getPrerequisites(@PathVariable Long id) {
        return knowledgeGraphService.getDirectPrerequisites(id);
    }
}
