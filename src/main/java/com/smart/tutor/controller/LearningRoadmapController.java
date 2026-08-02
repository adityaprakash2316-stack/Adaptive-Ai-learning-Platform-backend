package com.smart.tutor.controller;

import com.smart.tutor.dto.CreateRoadmapRequest;
import com.smart.tutor.dto.CustomRoadmapDTO;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.service.LearningRoadmapService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Learning Planner Mode 4: Custom Roadmap. Launching a node returns a
 * TutoringTurnResponse and hands off to the same TutoringController chat
 * chain the AI Tutor page already uses -- see LearningRoadmapService's
 * javadoc.
 */
@RestController
@RequestMapping("/api/learning-planner/roadmaps")
@CrossOrigin(origins = "*")
public class LearningRoadmapController {

    private final LearningRoadmapService learningRoadmapService;

    public LearningRoadmapController(LearningRoadmapService learningRoadmapService) {
        this.learningRoadmapService = learningRoadmapService;
    }

    @GetMapping
    public List<CustomRoadmapDTO> roadmapsForStudent(@RequestParam Long studentId) {
        return learningRoadmapService.roadmapsForStudent(studentId);
    }

    @PostMapping
    public CustomRoadmapDTO createRoadmap(@Valid @RequestBody CreateRoadmapRequest request) {
        return learningRoadmapService.createRoadmap(request);
    }

    @GetMapping("/{roadmapId}")
    public CustomRoadmapDTO getRoadmap(@PathVariable Long roadmapId) {
        return learningRoadmapService.getRoadmap(roadmapId);
    }

    @PostMapping("/nodes/{nodeId}/launch")
    public TutoringTurnResponse launchNode(@PathVariable Long nodeId) {
        return learningRoadmapService.launchNode(nodeId);
    }

    @PostMapping("/nodes/{nodeId}/complete")
    public CustomRoadmapDTO completeNode(@PathVariable Long nodeId) {
        return learningRoadmapService.completeNode(nodeId);
    }
}