package com.smart.tutor.controller;

import com.smart.tutor.intelligence.IntelligenceService;
import com.smart.tutor.intelligence.UnifiedStudentIntelligenceProfile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/intelligence")
public class IntelligenceController {

    private final IntelligenceService service;

    public IntelligenceController(IntelligenceService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}/student-dashboard")
    public UnifiedStudentIntelligenceProfile studentDashboard(@PathVariable Long studentId) {
        return service.studentDashboard(studentId);
    }
}
