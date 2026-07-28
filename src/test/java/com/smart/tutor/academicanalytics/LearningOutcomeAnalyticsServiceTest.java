package com.smart.tutor.academicanalytics;

import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.learningpath.GoalLearningPathService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningOutcomeAnalyticsServiceTest {

    @Mock private GoalLearningPathService goalLearningPathService;

    @Test
    void aggregatesGoalCompletionAcrossStudents() {
        when(goalLearningPathService.preview(1L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(goalLearningPathService.preview(2L)).thenReturn(InsightsTestFixtures.learningPathResult());

        LearningOutcomeAnalyticsService service = new LearningOutcomeAnalyticsService(goalLearningPathService);
        LearningOutcomeInsight result = service.analyze(List.of(1L, 2L));

        assertThat(result.totalGoals()).isEqualTo(2);
        assertThat(result.studentCount()).isEqualTo(2);
    }

    @Test
    void returnsEmptyForNoStudents() {
        LearningOutcomeAnalyticsService service = new LearningOutcomeAnalyticsService(goalLearningPathService);
        assertThat(service.analyze(List.of())).isEqualTo(LearningOutcomeInsight.empty());
    }
}
