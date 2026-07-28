package com.smart.tutor.controller;

import com.smart.tutor.academicanalytics.AcademicAnalyticsReport;
import com.smart.tutor.academicanalytics.AcademicAnalyticsService;
import com.smart.tutor.academicanalytics.AcademicAnalyticsSnapshotService;
import com.smart.tutor.academicanalytics.AcademicKpiEngine;
import com.smart.tutor.academicanalytics.AcademicKpiSet;
import com.smart.tutor.academicanalytics.export.AcademicAnalyticsExportService;
import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.model.AcademicAnalyticsSnapshot;
import com.smart.tutor.repository.EnrollmentRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/academic-analytics")
public class AcademicAnalyticsController {

    private final AcademicAnalyticsService academicAnalyticsService;
    private final AcademicAnalyticsSnapshotService snapshotService;
    private final AcademicAnalyticsExportService exportService;
    private final LearningAnalyticsService learningAnalyticsService;
    private final AcademicKpiEngine kpiEngine;
    private final EnrollmentRepository enrollmentRepository;

    public AcademicAnalyticsController(AcademicAnalyticsService academicAnalyticsService,
                                        AcademicAnalyticsSnapshotService snapshotService,
                                        AcademicAnalyticsExportService exportService,
                                        LearningAnalyticsService learningAnalyticsService,
                                        AcademicKpiEngine kpiEngine, EnrollmentRepository enrollmentRepository) {
        this.academicAnalyticsService = academicAnalyticsService;
        this.snapshotService = snapshotService;
        this.exportService = exportService;
        this.learningAnalyticsService = learningAnalyticsService;
        this.kpiEngine = kpiEngine;
        this.enrollmentRepository = enrollmentRepository;
    }

    @GetMapping("/student/{studentId}")
    public LearningAnalyticsReport studentAnalytics(@PathVariable Long studentId) {
        return learningAnalyticsService.preview(studentId);
    }

    @GetMapping("/classroom/{classroomId}")
    public AcademicAnalyticsReport classroomAnalytics(@PathVariable Long classroomId) {
        return academicAnalyticsService.classroomReport(classroomId);
    }

    @GetMapping("/course/{courseId}")
    public AcademicAnalyticsReport courseAnalytics(@PathVariable Long courseId) {
        return academicAnalyticsService.courseReport(courseId);
    }

    @GetMapping("/institution/{institutionId}")
    public AcademicAnalyticsReport institutionAnalytics(@PathVariable Long institutionId) {
        return academicAnalyticsService.institutionReport(institutionId);
    }

    @GetMapping("/teacher")
    public AcademicAnalyticsReport teacherAnalytics(@RequestParam String teacherName) {
        return academicAnalyticsService.teacherReport(teacherName);
    }

    @GetMapping("/classroom/{classroomId}/kpis")
    public AcademicKpiSet classroomKpis(@PathVariable Long classroomId) {
        List<Long> studentIds = enrollmentRepository.findByClassroomId(classroomId).stream()
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return kpiEngine.compute(studentIds);
    }

    @GetMapping("/realtime/classroom/{classroomId}")
    public AcademicAnalyticsReport realTimeClassroomDashboard(@PathVariable Long classroomId) {
        return academicAnalyticsService.realTimeClassroomDashboard(classroomId);
    }

    @GetMapping("/realtime/institution/{institutionId}")
    public AcademicAnalyticsReport realTimeInstitutionDashboard(@PathVariable Long institutionId) {
        return academicAnalyticsService.realTimeInstitutionDashboard(institutionId);
    }

    @PostMapping("/classroom/{classroomId}/snapshot")
    public AcademicAnalyticsSnapshot snapshotClassroom(@PathVariable Long classroomId) {
        return snapshotService.record(academicAnalyticsService.classroomReport(classroomId));
    }

    @PostMapping("/institution/{institutionId}/snapshot")
    public AcademicAnalyticsSnapshot snapshotInstitution(@PathVariable Long institutionId) {
        return snapshotService.record(academicAnalyticsService.institutionReport(institutionId));
    }

    @GetMapping("/snapshots")
    public List<AcademicAnalyticsSnapshot> snapshots(@RequestParam(required = false) String scopeType,
                                                       @RequestParam(required = false) Long scopeId) {
        return scopeType == null ? snapshotService.recent() : snapshotService.forScope(scopeType, scopeId);
    }

    @GetMapping("/export/classroom/{classroomId}/pdf")
    public ResponseEntity<byte[]> exportClassroomPdf(@PathVariable Long classroomId) {
        byte[] pdf = exportService.toPdf(academicAnalyticsService.classroomReport(classroomId));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"classroom-" + classroomId + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/export/classroom/{classroomId}/csv")
    public ResponseEntity<byte[]> exportClassroomCsv(@PathVariable Long classroomId) {
        byte[] csv = exportService.toCsv(academicAnalyticsService.classroomReport(classroomId));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"classroom-" + classroomId + ".csv\"")
                .body(csv);
    }

    @GetMapping("/export/institution/{institutionId}/pdf")
    public ResponseEntity<byte[]> exportInstitutionPdf(@PathVariable Long institutionId) {
        byte[] pdf = exportService.toPdf(academicAnalyticsService.institutionReport(institutionId));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"institution-" + institutionId + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/export/institution/{institutionId}/csv")
    public ResponseEntity<byte[]> exportInstitutionCsv(@PathVariable Long institutionId) {
        byte[] csv = exportService.toCsv(academicAnalyticsService.institutionReport(institutionId));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"institution-" + institutionId + ".csv\"")
                .body(csv);
    }
}
