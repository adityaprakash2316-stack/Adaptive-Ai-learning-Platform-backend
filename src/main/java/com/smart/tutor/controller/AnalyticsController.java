package com.smart.tutor.controller;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.dto.TeacherDashboardResponse;
import com.smart.tutor.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/teacher")
    public TeacherDashboardResponse teacherDashboard() {
        return analyticsService.buildTeacherDashboard();
    }

    @GetMapping("/student/{studentId}")
    public StudentDashboardResponse studentDashboard(@PathVariable Long studentId) {
        return analyticsService.buildStudentDashboard(studentId);
    }
}
