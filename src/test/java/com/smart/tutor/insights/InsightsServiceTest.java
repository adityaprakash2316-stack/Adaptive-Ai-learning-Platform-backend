package com.smart.tutor.insights;

import com.smart.tutor.analytics.AnalyticsHistoryService;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.Student;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsightsServiceTest {

    @Mock private LearningAnalyticsService learningAnalyticsService;
    @Mock private AnalyticsHistoryService analyticsHistoryService;
    @Mock private GoalLearningPathService goalLearningPathService;
    @Mock private RecommendationService recommendationService;
    @Mock private PersonalizationService personalizationService;
    @Mock private StudentConceptMasteryRepository studentConceptMasteryRepository;
    @Mock private ConceptRepository conceptRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private InsightsHistoryService historyService;
    @Mock private InsightsAuditService auditService;

    private InsightsService service;

    @BeforeEach
    void setUp() {
        when(learningAnalyticsService.preview(1L)).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(1L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(recommendationService.preview(1L)).thenReturn(InsightsTestFixtures.recommendationResult());
        when(personalizationService.preview(1L)).thenReturn(InsightsTestFixtures.personalizationProfile());
        when(studentConceptMasteryRepository.findByStudentId(1L)).thenReturn(List.of());
        when(analyticsHistoryService.forStudent(1L)).thenReturn(List.of());

        InsightsAggregator aggregator = new InsightsAggregator(
                new WeakTopicAnalyzer(), new StrongTopicAnalyzer(), new ConceptMasteryAnalyzer(),
                new LearningTrendAnalyzer(), new TimeBasedPerformanceAnalyzer(), new GoalAchievementAnalyzer(),
                new SkillGrowthTracker(), new StubActionableInsightGenerator());

        service = new InsightsService(learningAnalyticsService, analyticsHistoryService, goalLearningPathService,
                recommendationService, personalizationService, studentConceptMasteryRepository, conceptRepository,
                studentRepository, aggregator, historyService, auditService, new TeacherInsightDashboardBuilder(),
                new InsightsMetrics());
    }

    @Test
    void previewBuildsReportWithoutPersistingHistory() {
        PersonalizedLearningReport report = service.preview(1L);

        assertThat(report.studentId()).isEqualTo(1L);
        verify(historyService, never()).record(org.mockito.ArgumentMatchers.any());
        verify(auditService, never()).record(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void generatePersistsHistoryAndAudit() {
        PersonalizedLearningReport report = service.generate(1L);

        assertThat(report.studentId()).isEqualTo(1L);
        verify(historyService).record(report);
        verify(auditService).record(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(report));
    }

    @Test
    void teacherDashboardAggregatesAcrossStudents() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Ada");
        when(studentRepository.findAllById(anyList())).thenReturn(List.of(student));

        TeacherInsightDashboard dashboard = service.teacherDashboard(List.of(1L));

        assertThat(dashboard.studentCount()).isEqualTo(1);
        assertThat(dashboard.allStudents().get(0).studentName()).isEqualTo("Ada");
    }

    private static class StubActionableInsightGenerator extends ActionableInsightGenerator {
        StubActionableInsightGenerator() {
            super(null);
        }

        @Override
        public List<ActionableInsight> generate(InsightsContext context, List<TopicInsight> weakTopics,
                                                  List<TopicInsight> strongTopics, GoalAchievementInsight goals) {
            return List.of();
        }
    }
}
