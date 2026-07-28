package com.smart.tutor.insights;

import com.smart.tutor.analytics.AnalyticsHistoryService;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.Student;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.repository.StudentRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class InsightsService {

    public static final String REPORT_CACHE = "learningInsightsReports";

    private final LearningAnalyticsService learningAnalyticsService;
    private final AnalyticsHistoryService analyticsHistoryService;
    private final GoalLearningPathService goalLearningPathService;
    private final RecommendationService recommendationService;
    private final PersonalizationService personalizationService;
    private final StudentConceptMasteryRepository studentConceptMasteryRepository;
    private final ConceptRepository conceptRepository;
    private final StudentRepository studentRepository;
    private final InsightsAggregator aggregator;
    private final InsightsHistoryService historyService;
    private final InsightsAuditService auditService;
    private final TeacherInsightDashboardBuilder dashboardBuilder;
    private final InsightsMetrics metrics;

    public InsightsService(LearningAnalyticsService learningAnalyticsService,
                            AnalyticsHistoryService analyticsHistoryService,
                            GoalLearningPathService goalLearningPathService,
                            RecommendationService recommendationService,
                            PersonalizationService personalizationService,
                            StudentConceptMasteryRepository studentConceptMasteryRepository,
                            ConceptRepository conceptRepository,
                            StudentRepository studentRepository,
                            InsightsAggregator aggregator,
                            InsightsHistoryService historyService,
                            InsightsAuditService auditService,
                            TeacherInsightDashboardBuilder dashboardBuilder,
                            InsightsMetrics metrics) {
        this.learningAnalyticsService = learningAnalyticsService;
        this.analyticsHistoryService = analyticsHistoryService;
        this.goalLearningPathService = goalLearningPathService;
        this.recommendationService = recommendationService;
        this.personalizationService = personalizationService;
        this.studentConceptMasteryRepository = studentConceptMasteryRepository;
        this.conceptRepository = conceptRepository;
        this.studentRepository = studentRepository;
        this.aggregator = aggregator;
        this.historyService = historyService;
        this.auditService = auditService;
        this.dashboardBuilder = dashboardBuilder;
        this.metrics = metrics;
    }

    public InsightsContext buildContext(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");

        var analyticsReport = learningAnalyticsService.preview(studentId);
        var learningPathResult = goalLearningPathService.preview(studentId);
        var recommendationResult = recommendationService.preview(studentId);
        var personalizationProfile = personalizationService.preview(studentId);
        List<StudentConceptMastery> masteries = studentConceptMasteryRepository.findByStudentId(studentId);
        var historicalSnapshots = analyticsHistoryService.forStudent(studentId);

        List<Long> conceptIds = masteries.stream().map(StudentConceptMastery::getConceptId).distinct().toList();
        Map<Long, String> names = conceptIds.isEmpty() ? Map.of() : conceptRepository.findAllById(conceptIds).stream()
                .collect(Collectors.toMap(Concept::getId, Concept::getName));
        Map<Long, String> subjects = conceptIds.isEmpty() ? Map.of() : conceptRepository.findAllById(conceptIds).stream()
                .collect(Collectors.toMap(Concept::getId, Concept::getSubject));

        return new InsightsContext(studentId, analyticsReport, learningPathResult, recommendationResult,
                personalizationProfile, masteries, names, subjects, historicalSnapshots);
    }

    @Cacheable(cacheNames = REPORT_CACHE, key = "#studentId")
    public PersonalizedLearningReport preview(Long studentId) {
        metrics.recordCacheMiss();
        try {
            InsightsContext context = buildContext(studentId);
            return aggregator.aggregate(context);
        } catch (RuntimeException ex) {
            metrics.recordFailure();
            throw ex;
        }
    }

    @CacheEvict(cacheNames = REPORT_CACHE, key = "#studentId")
    public PersonalizedLearningReport generate(Long studentId) {
        try {
            InsightsContext context = buildContext(studentId);
            PersonalizedLearningReport report = aggregator.aggregate(context);
            historyService.record(report);
            auditService.record(context, report);
            metrics.recordReportGenerated();
            return report;
        } catch (RuntimeException ex) {
            metrics.recordFailure();
            throw ex;
        }
    }

    @CacheEvict(cacheNames = REPORT_CACHE, key = "#studentId")
    public void evictCache(Long studentId) {
    }

    public TeacherInsightDashboard teacherDashboard(List<Long> studentIds) {
        List<Student> students = studentIds == null || studentIds.isEmpty()
                ? studentRepository.findAll()
                : studentRepository.findAllById(studentIds);

        Map<Long, String> names = students.stream().collect(Collectors.toMap(Student::getId, Student::getName));
        List<PersonalizedLearningReport> reports = students.stream()
                .map(s -> preview(s.getId()))
                .toList();

        return dashboardBuilder.build(reports, names);
    }

    public InsightsMetrics.InsightsMetricsSnapshot metricsSnapshot() {
        return metrics.snapshot();
    }
}
