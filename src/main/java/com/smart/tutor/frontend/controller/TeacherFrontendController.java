package com.smart.tutor.frontend.controller;

import com.smart.tutor.dto.TeacherDashboardResponse;
import com.smart.tutor.frontend.assembler.TeacherOverviewAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.teacher.AtRiskStudentDTO;
import com.smart.tutor.frontend.dto.teacher.TeacherOverviewDTO;
import com.smart.tutor.frontend.responses.FrontendResponseFactory;
import com.smart.tutor.model.Student;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.service.AnalyticsService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Frontend gateway for the teacher-facing view. {@code AnalyticsService.buildTeacherDashboard()}
 * is a system-wide aggregate (there is no per-teacher identity in the backend yet), and it calls
 * an LLM-backed narrative agent, so both endpoints here are cached for a short window rather than
 * recomputed on every request.
 */
@RestController
@RequestMapping("/api/frontend/teacher")
@Transactional(readOnly = true)
public class TeacherFrontendController {

    private final AnalyticsService analyticsService;
    private final StudentRepository studentRepository;
    private final TeacherOverviewAssembler teacherOverviewAssembler;
    private final FrontendResponseFactory responseFactory;

    public TeacherFrontendController(AnalyticsService analyticsService, StudentRepository studentRepository,
                                      TeacherOverviewAssembler teacherOverviewAssembler,
                                      FrontendResponseFactory responseFactory) {
        this.analyticsService = analyticsService;
        this.studentRepository = studentRepository;
        this.teacherOverviewAssembler = teacherOverviewAssembler;
        this.responseFactory = responseFactory;
    }

    @GetMapping("/overview")
    @Cacheable(cacheNames = "frontendTeacherOverview")
    public ResponseEntity<ApiResponse<TeacherOverviewDTO>> overview() {
        TeacherDashboardResponse dashboard = analyticsService.buildTeacherDashboard();
        return ResponseEntity.ok(responseFactory.ok(teacherOverviewAssembler.assembleOverview(dashboard)));
    }

    @GetMapping("/at-risk-students")
    @Cacheable(cacheNames = "frontendAtRiskStudents")
    public ResponseEntity<ApiResponse<List<AtRiskStudentDTO>>> atRiskStudents() {
        TeacherDashboardResponse dashboard = analyticsService.buildTeacherDashboard();

        List<Long> atRiskIds = dashboard.getAtRiskStudentIds() == null ? List.of() : dashboard.getAtRiskStudentIds();
        Map<Long, Student> studentsById = atRiskIds.stream()
                .map(id -> studentRepository.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Student::getId, s -> s));

        List<AtRiskStudentDTO> atRiskStudents = teacherOverviewAssembler.assembleAtRiskStudents(dashboard,
                studentsById);
        return ResponseEntity.ok(responseFactory.ok(atRiskStudents));
    }
}
