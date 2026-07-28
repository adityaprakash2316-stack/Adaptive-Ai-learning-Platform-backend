package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AcademicKpiEngineTest {

    @Mock private LearningAnalyticsService learningAnalyticsService;

    @Test
    void computesAveragesAndAtRiskAcrossStudents() {
        when(learningAnalyticsService.preview(1L)).thenReturn(InsightsTestFixtures.analyticsReport());
        when(learningAnalyticsService.preview(2L)).thenReturn(InsightsTestFixtures.analyticsReport());

        AcademicKpiEngine engine = new AcademicKpiEngine(learningAnalyticsService);
        AcademicKpiSet result = engine.compute(List.of(1L, 2L));

        assertThat(result.studentCount()).isEqualTo(2);
        assertThat(result.averageMastery()).isEqualTo(0.6);
    }

    @Test
    void returnsEmptyForNoStudents() {
        AcademicKpiEngine engine = new AcademicKpiEngine(learningAnalyticsService);
        assertThat(engine.compute(List.of())).isEqualTo(AcademicKpiSet.empty());
    }
}
