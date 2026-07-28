package com.smart.tutor.controller;

import com.smart.tutor.dto.BehaviorAnalyticsResponse;
import com.smart.tutor.dto.BehaviorDTO;
import com.smart.tutor.dto.LearningMetricsDTO;
import com.smart.tutor.mapper.BehaviorMapper;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.service.behavior.BehaviorAnalyticsService;
import com.smart.tutor.service.behavior.BehaviorService;
import com.smart.tutor.service.behavior.DatasetExportService;
import com.smart.tutor.service.metrics.LearningMetricsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Behavior Controller (Phase 2, Module 2 API surface + Modules 8/9).
 *
 * No business logic lives here -- same rule as every Phase 1 controller.
 * This just exposes what BehaviorService / StudentLearningProfileRepository
 * / BehaviorAnalyticsService / DatasetExportService already computed.
 */
@RestController
@RequestMapping("/api/behavior")
@CrossOrigin(origins = "*")
public class BehaviorController {

    private final BehaviorService behaviorService;
    private final BehaviorMapper behaviorMapper;
    private final StudentLearningProfileRepository profileRepository;
    private final BehaviorAnalyticsService analyticsService;
    private final DatasetExportService datasetExportService;
    private final LearningMetricsService learningMetricsService;

    public BehaviorController(BehaviorService behaviorService,
                               BehaviorMapper behaviorMapper,
                               StudentLearningProfileRepository profileRepository,
                               BehaviorAnalyticsService analyticsService,
                               DatasetExportService datasetExportService,
                               LearningMetricsService learningMetricsService) {
        this.behaviorService = behaviorService;
        this.behaviorMapper = behaviorMapper;
        this.profileRepository = profileRepository;
        this.analyticsService = analyticsService;
        this.datasetExportService = datasetExportService;
        this.learningMetricsService = learningMetricsService;
    }

    @GetMapping("/student/{studentId}")
    public List<BehaviorDTO> forStudent(@PathVariable Long studentId) {
        return behaviorService.forStudent(studentId).stream().map(behaviorMapper::toDto).toList();
    }

    @GetMapping("/session/{sessionId}")
    public List<BehaviorDTO> forSession(@PathVariable Long sessionId) {
        return behaviorService.forSession(sessionId).stream().map(behaviorMapper::toDto).toList();
    }

    @GetMapping("/concept/{conceptId}")
    public List<BehaviorDTO> forConcept(@PathVariable Long conceptId) {
        return behaviorService.forConcept(conceptId).stream().map(behaviorMapper::toDto).toList();
    }

    @GetMapping("/profile/{studentId}")
    public ResponseEntity<StudentLearningProfile> profile(@PathVariable Long studentId) {
        return profileRepository.findByStudentId(studentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/analytics")
    public BehaviorAnalyticsResponse platformAnalytics() {
        return analyticsService.platformAnalytics();
    }

    @GetMapping("/analytics/student/{studentId}")
    public BehaviorAnalyticsResponse studentAnalytics(@PathVariable Long studentId) {
        return analyticsService.studentAnalytics(studentId);
    }

    @GetMapping(value = "/dataset/export", produces = "text/csv")
    public ResponseEntity<String> exportDataset() {
        return csvResponse(datasetExportService.exportAllAsCsv(), "student_behaviors.csv");
    }

    @GetMapping(value = "/dataset/export/student/{studentId}", produces = "text/csv")
    public ResponseEntity<String> exportStudentDataset(@PathVariable Long studentId) {
        return csvResponse(datasetExportService.exportStudentAsCsv(studentId), "student_" + studentId + "_behaviors.csv");
    }

    @GetMapping(value = "/dataset/export/features", produces = "text/csv")
    public ResponseEntity<String> exportFeatureDataset() {
        return csvResponse(datasetExportService.exportFeaturesAsCsv(), "student_behavior_features.csv");
    }

    @GetMapping(value = "/dataset/export/features/student/{studentId}", produces = "text/csv")
    public ResponseEntity<String> exportStudentFeatureDataset(@PathVariable Long studentId) {
        return csvResponse(datasetExportService.exportStudentFeaturesAsCsv(studentId),
                "student_" + studentId + "_features.csv");
    }

    @GetMapping("/metrics/{studentId}")
    public LearningMetricsDTO metrics(@PathVariable Long studentId) {
        return learningMetricsService.computeFor(studentId);
    }

    @GetMapping("/dataset/metadata")
    public com.smart.tutor.service.behavior.DatasetMetadata datasetMetadata() {
        return datasetExportService.datasetMetadata();
    }

    @GetMapping("/dataset/metadata/student/{studentId}")
    public com.smart.tutor.service.behavior.DatasetMetadata studentDatasetMetadata(@PathVariable Long studentId) {
        return datasetExportService.studentDatasetMetadata(studentId);
    }

    private ResponseEntity<String> csvResponse(String csv, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(csv);
    }
}
