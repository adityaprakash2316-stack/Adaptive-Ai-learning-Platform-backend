package com.smart.tutor.controller;

import com.smart.tutor.assignment.AssignmentResponse;
import com.smart.tutor.assignment.AssignmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Backs the student-facing Assignments page. Previously had no backend
 * resource at all - the frontend was pointed at a literal
 * /UNMAPPED/assignments placeholder path.
 */
@RestController
@RequestMapping("/api/v1/assignments")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @GetMapping("/student/{studentId}")
    public List<AssignmentResponse> forStudent(@PathVariable Long studentId) {
        return service.forStudent(studentId);
    }

    @PostMapping("/{id}/submit")
    public AssignmentResponse submit(@PathVariable Long id) {
        return service.submit(id);
    }
}