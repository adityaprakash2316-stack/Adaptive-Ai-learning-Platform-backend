package com.smart.tutor.frontend.controller;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceService;
import com.smart.tutor.frontend.assembler.StudentDashboardAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.mapper.StudentFrontendMapper;
import com.smart.tutor.frontend.viewmodel.DashboardViewModel;
import com.smart.tutor.model.Student;
import com.smart.tutor.repository.LessonHistoryRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.service.AnalyticsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Frontend gateway for {@code GET /api/frontend/dashboard/{studentId}}. Pulls the student's
 * profile, the Phase 5 {@link EducationalIntelligenceProfile} (which already integrates analytics,
 * personalization, knowledge gap, recommendation, difficulty, learning path, and reflection), and
 * the legacy {@link AnalyticsService} dashboard, then hands them to {@link
 * StudentDashboardAssembler} for composition. No new analysis happens here.
 */
@RestController
@RequestMapping("/api/frontend/dashboard")
@Transactional(readOnly = true)
public class DashboardFrontendController {

    private final StudentRepository studentRepository;
    private final LessonHistoryRepository lessonHistoryRepository;
    private final AnalyticsService analyticsService;
    private final EducationalIntelligenceService educationalIntelligenceService;
    private final StudentFrontendMapper studentMapper;
    private final StudentDashboardAssembler dashboardAssembler;

    public DashboardFrontendController(StudentRepository studentRepository,
                                        LessonHistoryRepository lessonHistoryRepository,
                                        AnalyticsService analyticsService,
                                        EducationalIntelligenceService educationalIntelligenceService,
                                        StudentFrontendMapper studentMapper,
                                        StudentDashboardAssembler dashboardAssembler) {
        this.studentRepository = studentRepository;
        this.lessonHistoryRepository = lessonHistoryRepository;
        this.analyticsService = analyticsService;
        this.educationalIntelligenceService = educationalIntelligenceService;
        this.studentMapper = studentMapper;
        this.dashboardAssembler = dashboardAssembler;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<DashboardViewModel>> dashboard(@PathVariable Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Student not found: " + studentId));

        StudentProfileDTO profile = studentMapper.toProfileDto(student);
        StudentDashboardResponse legacyDashboard = analyticsService.buildStudentDashboard(studentId);
        EducationalIntelligenceProfile intelligenceProfile = educationalIntelligenceService.preview(studentId);
        long totalLessonsDelivered = lessonHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId).size();

        DashboardViewModel viewModel = dashboardAssembler.assemble(profile, legacyDashboard, intelligenceProfile,
                totalLessonsDelivered);

        return ResponseEntity.ok(ApiResponse.ok(viewModel));
    }
}
