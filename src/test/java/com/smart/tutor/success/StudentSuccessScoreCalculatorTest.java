package com.smart.tutor.success;

import com.smart.tutor.analytics.AnalyticsHistoryService;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentSuccessScoreCalculatorTest {

    @Mock private LearningAnalyticsService learningAnalyticsService;
    @Mock private AnalyticsHistoryService analyticsHistoryService;
    @Mock private GoalLearningPathService goalLearningPathService;
    @Mock private StudentConceptMasteryRepository studentConceptMasteryRepository;

    @Test
    void computesAllEightMetrics() {
        when(learningAnalyticsService.preview(1L)).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(1L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(analyticsHistoryService.forStudent(1L)).thenReturn(List.of());
        when(studentConceptMasteryRepository.findByStudentId(1L)).thenReturn(List.of());

        StudentSuccessScoreCalculator calculator = new StudentSuccessScoreCalculator(learningAnalyticsService,
                analyticsHistoryService, goalLearningPathService, studentConceptMasteryRepository);

        StudentSuccessScore score = calculator.compute(1L);

        assertThat(score.academicSuccess()).isEqualTo(0.6);
        assertThat(score.overallSuccessIndex()).isBetween(0.0, 1.0);
        assertThat(score.computedAt()).isNotNull();
    }

    @Test
    void skillMasteryFallsBackToAcademicSuccessWhenNoConceptsTracked() {
        when(learningAnalyticsService.preview(2L)).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(2L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(analyticsHistoryService.forStudent(2L)).thenReturn(List.of());
        when(studentConceptMasteryRepository.findByStudentId(2L)).thenReturn(List.of());

        StudentSuccessScoreCalculator calculator = new StudentSuccessScoreCalculator(learningAnalyticsService,
                analyticsHistoryService, goalLearningPathService, studentConceptMasteryRepository);

        StudentSuccessScore score = calculator.compute(2L);

        assertThat(score.skillMastery()).isEqualTo(score.academicSuccess());
    }
}
