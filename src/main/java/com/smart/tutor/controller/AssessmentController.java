package com.smart.tutor.controller;

import com.smart.tutor.assessment.AssessmentService;
import com.smart.tutor.model.Assessment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Backs the student-facing Assessments page (practice quizzes / knowledge
 * checks). Previously had no backend resource at all - the frontend was
 * pointed at a literal /UNMAPPED/assessments placeholder path.
 */
@RestController
@RequestMapping("/api/v1/assessments")
public class AssessmentController {

    private final AssessmentService service;

    public AssessmentController(AssessmentService service) {
        this.service = service;
    }

    @GetMapping("/student/{studentId}")
    public List<Assessment> forStudent(@PathVariable Long studentId) {
        return service.forStudent(studentId);
    }

    @PostMapping("/{id}/start")
    public Assessment start(@PathVariable Long id) {
        return service.start(id);
    }
}