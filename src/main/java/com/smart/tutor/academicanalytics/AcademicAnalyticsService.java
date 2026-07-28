package com.smart.tutor.academicanalytics;

import com.smart.tutor.model.Classroom;
import com.smart.tutor.model.Course;
import com.smart.tutor.repository.ClassroomRepository;
import com.smart.tutor.repository.CourseRepository;
import com.smart.tutor.repository.EnrollmentRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class AcademicAnalyticsService {

    public static final String REPORT_CACHE = "academicAnalyticsReports";

    private final AcademicKpiEngine kpiEngine;
    private final PerformanceDistributionAnalyzer distributionAnalyzer;
    private final AttendanceAnalyticsService attendanceAnalyticsService;
    private final LearningOutcomeAnalyticsService learningOutcomeAnalyticsService;
    private final HistoricalAnalyticsService historicalAnalyticsService;
    private final PredictiveEducationalAnalyticsService predictiveEducationalAnalyticsService;
    private final ClassroomRepository classroomRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AcademicAnalyticsService(AcademicKpiEngine kpiEngine, PerformanceDistributionAnalyzer distributionAnalyzer,
                                     AttendanceAnalyticsService attendanceAnalyticsService,
                                     LearningOutcomeAnalyticsService learningOutcomeAnalyticsService,
                                     HistoricalAnalyticsService historicalAnalyticsService,
                                     PredictiveEducationalAnalyticsService predictiveEducationalAnalyticsService,
                                     ClassroomRepository classroomRepository, CourseRepository courseRepository,
                                     EnrollmentRepository enrollmentRepository) {
        this.kpiEngine = kpiEngine;
        this.distributionAnalyzer = distributionAnalyzer;
        this.attendanceAnalyticsService = attendanceAnalyticsService;
        this.learningOutcomeAnalyticsService = learningOutcomeAnalyticsService;
        this.historicalAnalyticsService = historicalAnalyticsService;
        this.predictiveEducationalAnalyticsService = predictiveEducationalAnalyticsService;
        this.classroomRepository = classroomRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Cacheable(cacheNames = REPORT_CACHE, key = "'classroom:' + #classroomId")
    public AcademicAnalyticsReport classroomReport(Long classroomId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found: " + classroomId));
        List<Long> studentIds = enrollmentRepository.findByClassroomId(classroomId).stream()
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return build(AcademicAnalyticsReport.ScopeType.CLASSROOM, classroomId, classroom.getName(), studentIds,
                attendanceAnalyticsService.analyze(classroomId));
    }

    @Cacheable(cacheNames = REPORT_CACHE, key = "'course:' + #courseId")
    public AcademicAnalyticsReport courseReport(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));
        List<Long> classroomIds = classroomRepository.findByCourseId(courseId).stream()
                .map(Classroom::getId)
                .toList();
        List<Long> studentIds = classroomIds.stream()
                .flatMap(id -> enrollmentRepository.findByClassroomId(id).stream())
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return build(AcademicAnalyticsReport.ScopeType.COURSE, courseId, course.getTitle(), studentIds,
                attendanceAnalyticsService.analyze(classroomIds));
    }

    @Cacheable(cacheNames = REPORT_CACHE, key = "'institution:' + #institutionId")
    public AcademicAnalyticsReport institutionReport(Long institutionId) {
        List<Course> courses = courseRepository.findByInstitutionId(institutionId);
        List<Long> classroomIds = courses.stream()
                .flatMap(c -> classroomRepository.findByCourseId(c.getId()).stream())
                .map(Classroom::getId)
                .toList();
        List<Long> studentIds = classroomIds.stream()
                .flatMap(id -> enrollmentRepository.findByClassroomId(id).stream())
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return build(AcademicAnalyticsReport.ScopeType.INSTITUTION, institutionId, "Institution #" + institutionId,
                studentIds, attendanceAnalyticsService.analyze(classroomIds));
    }

    @Cacheable(cacheNames = REPORT_CACHE, key = "'teacher:' + #teacherName")
    public AcademicAnalyticsReport teacherReport(String teacherName) {
        Objects.requireNonNull(teacherName, "teacherName");
        List<Long> classroomIds = classroomRepository.findByTeacherName(teacherName).stream()
                .map(Classroom::getId)
                .toList();
        List<Long> studentIds = classroomIds.stream()
                .flatMap(id -> enrollmentRepository.findByClassroomId(id).stream())
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return build(AcademicAnalyticsReport.ScopeType.TEACHER, null, teacherName, studentIds,
                attendanceAnalyticsService.analyze(classroomIds));
    }

    @CacheEvict(cacheNames = REPORT_CACHE, allEntries = true)
    public void evictAllCaches() {
    }

    public AcademicAnalyticsReport realTimeClassroomDashboard(Long classroomId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found: " + classroomId));
        List<Long> studentIds = enrollmentRepository.findByClassroomId(classroomId).stream()
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return build(AcademicAnalyticsReport.ScopeType.CLASSROOM, classroomId, classroom.getName(), studentIds,
                attendanceAnalyticsService.analyze(classroomId));
    }

    public AcademicAnalyticsReport realTimeInstitutionDashboard(Long institutionId) {
        List<Course> courses = courseRepository.findByInstitutionId(institutionId);
        List<Long> classroomIds = courses.stream()
                .flatMap(c -> classroomRepository.findByCourseId(c.getId()).stream())
                .map(Classroom::getId)
                .toList();
        List<Long> studentIds = classroomIds.stream()
                .flatMap(id -> enrollmentRepository.findByClassroomId(id).stream())
                .map(com.smart.tutor.model.Enrollment::getStudentId)
                .distinct()
                .toList();
        return build(AcademicAnalyticsReport.ScopeType.INSTITUTION, institutionId, "Institution #" + institutionId,
                studentIds, attendanceAnalyticsService.analyze(classroomIds));
    }

    private AcademicAnalyticsReport build(AcademicAnalyticsReport.ScopeType scopeType, Long scopeId, String scopeName,
                                           List<Long> studentIds, AttendanceInsight attendance) {
        return new AcademicAnalyticsReport(
                UUID.randomUUID().toString(), scopeType, scopeId, scopeName,
                kpiEngine.compute(studentIds),
                distributionAnalyzer.analyze(studentIds),
                attendance,
                learningOutcomeAnalyticsService.analyze(studentIds),
                historicalAnalyticsService.analyze(studentIds),
                predictiveEducationalAnalyticsService.analyze(studentIds),
                LocalDateTime.now());
    }
}
