package com.smart.tutor.controller;

import com.smart.tutor.studyplan.GenerateStudyPlanRequest;
import com.smart.tutor.studyplan.StudyPlanItemResponse;
import com.smart.tutor.studyplan.StudyPlanService;
import com.smart.tutor.studyplan.ToggleStudyPlanItemRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Backs the student-facing Study Planner page: a day/time-based weekly
 * schedule. Distinct from PlanningController's /v1/planning/history, which
 * models execution-planning blueprints/strategies, not a weekly schedule -
 * that endpoint was never a real substitute for this feature and the
 * frontend's "toggle complete" action had no backend endpoint at all
 * (pointed at a literal /UNMAPPED/study-plan placeholder path).
 */
@RestController
@RequestMapping("/api/v1/study-plan")
public class StudyPlanController {

    private final StudyPlanService service;

    public StudyPlanController(StudyPlanService service) {
        this.service = service;
    }

    @GetMapping("/student/{studentId}")
    public List<StudyPlanItemResponse> forStudent(@PathVariable Long studentId) {
        return service.forStudent(studentId);
    }

    @PatchMapping("/{id}")
    public StudyPlanItemResponse toggle(@PathVariable Long id, @RequestBody ToggleStudyPlanItemRequest request) {
        return service.toggle(id, request.isCompleted());
    }

    /** "Generate my study plan": pulls real syllabus topics for the given subjects and
     * round-robins them across the given days. Replaces nothing automatically - each call
     * appends a fresh batch, so a student who wants a clean slate should clear their existing
     * items first (frontend concern, not enforced here). */
    @PostMapping("/generate")
    public List<StudyPlanItemResponse> generate(@Valid @RequestBody GenerateStudyPlanRequest request) {
        return service.generate(request);
    }
}