package com.smart.tutor.controller;

import com.smart.tutor.model.Intervention;
import com.smart.tutor.model.StudentSuccessScoreHistory;
import com.smart.tutor.success.StudentRiskProfile;
import com.smart.tutor.success.StudentSuccessDashboard;
import com.smart.tutor.success.StudentSuccessScore;
import com.smart.tutor.success.StudentSuccessService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/success")
public class StudentSuccessController {

    private final StudentSuccessService service;

    public StudentSuccessController(StudentSuccessService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}/dashboard")
    public StudentSuccessDashboard dashboard(@PathVariable Long studentId) {
        return service.dashboard(studentId);
    }

    @GetMapping("/{studentId}/score")
    public StudentSuccessScore score(@PathVariable Long studentId) {
        return service.score(studentId);
    }

    @GetMapping("/{studentId}/score/history")
    public List<StudentSuccessScoreHistory> scoreHistory(@PathVariable Long studentId) {
        return service.scoreHistory(studentId);
    }

    @GetMapping("/{studentId}/risk")
    public StudentRiskProfile risk(@PathVariable Long studentId) {
        return service.risk(studentId);
    }

    @GetMapping("/{studentId}/interventions")
    public List<Intervention> interventions(@PathVariable Long studentId) {
        return service.interventions(studentId);
    }

    @PostMapping("/{studentId}/interventions/generate")
    public List<Intervention> generateInterventions(@PathVariable Long studentId) {
        return service.generateInterventions(studentId);
    }
}
