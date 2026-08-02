package com.smart.tutor.controller;

import com.smart.tutor.dto.StudentExplanationDTO;
import com.smart.tutor.service.explainability.ExplainabilityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * "Why the tutor is doing this", surfaced to the student -- previously
 * ExplainabilityService's own javadoc said this data was for teacher
 * dashboards only; this is the same data, same repository, just a second
 * read path with student-friendly labels (StudentExplanationDTO) instead of
 * raw agent names.
 */
@RestController
@RequestMapping("/api/v1/explainability")
@CrossOrigin(origins = "*")
public class ExplainabilityController {

    private final ExplainabilityService explainabilityService;

    public ExplainabilityController(ExplainabilityService explainabilityService) {
        this.explainabilityService = explainabilityService;
    }

    @GetMapping("/{studentId}")
    public List<StudentExplanationDTO> forStudent(@PathVariable Long studentId) {
        return explainabilityService.forStudent(studentId).stream()
                .map(StudentExplanationDTO::from)
                .toList();
    }

    @GetMapping("/session/{sessionId}")
    public List<StudentExplanationDTO> forSession(@PathVariable Long sessionId) {
        return explainabilityService.forSession(sessionId).stream()
                .map(StudentExplanationDTO::from)
                .toList();
    }
}