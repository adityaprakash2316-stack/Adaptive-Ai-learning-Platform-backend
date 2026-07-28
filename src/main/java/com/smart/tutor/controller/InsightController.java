package com.smart.tutor.controller;

import com.smart.tutor.dto.*;
import com.smart.tutor.model.Concept;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.service.*;
import com.smart.tutor.service.agent.MisconceptionAgentInput;
import com.smart.tutor.service.agent.MisconceptionEngine;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insights")
@CrossOrigin(origins = "*")
public class InsightController {

    private final KnowledgeGapService knowledgeGapService;
    private final FeedbackService feedbackService;
    private final LearningPathService learningPathService;
    private final MisconceptionEngine misconceptionEngine;
    private final ConceptRepository conceptRepository;

    public InsightController(KnowledgeGapService knowledgeGapService,
                              FeedbackService feedbackService,
                              LearningPathService learningPathService,
                              MisconceptionEngine misconceptionEngine,
                              ConceptRepository conceptRepository) {
        this.knowledgeGapService = knowledgeGapService;
        this.feedbackService = feedbackService;
        this.learningPathService = learningPathService;
        this.misconceptionEngine = misconceptionEngine;
        this.conceptRepository = conceptRepository;
    }

    @GetMapping("/knowledge-gap")
    public KnowledgeGapResponse knowledgeGap(@RequestParam Long studentId, @RequestParam Long conceptId) {
        return knowledgeGapService.analyze(studentId, conceptId);
    }

    @GetMapping("/feedback/{sessionId}")
    public FeedbackResponse feedback(@PathVariable Long sessionId) {
        return feedbackService.generateFeedback(sessionId);
    }

    @GetMapping("/learning-path")
    public LearningPathResponse learningPath(@RequestParam Long studentId, @RequestParam Long conceptId) {
        return learningPathService.recommendNext(studentId, conceptId);
    }

    @PostMapping("/explain-misconception")
    public MisconceptionExplanation explainMisconception(@Valid @RequestBody MisconceptionRequest request) {
        Concept concept = conceptRepository.findById(request.getConceptId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown concept: " + request.getConceptId()));
        return misconceptionEngine.run(new MisconceptionAgentInput(
                concept, request.getStudentStatement(), request.getDetectedMisconception()));
    }
}
