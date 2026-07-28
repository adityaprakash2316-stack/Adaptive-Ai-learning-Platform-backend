package com.smart.tutor.success;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentRiskAnalyzerTest {

    @Mock private LearningAnalyticsService learningAnalyticsService;
    @Mock private GoalLearningPathService goalLearningPathService;
    @Mock private StudentConceptMasteryRepository studentConceptMasteryRepository;

    @Test
    void healthyStudentHasNoIndicators() {
        when(learningAnalyticsService.preview(1L)).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(1L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(studentConceptMasteryRepository.findByStudentId(1L)).thenReturn(List.of());

        StudentRiskAnalyzer analyzer = new StudentRiskAnalyzer(learningAnalyticsService, goalLearningPathService,
                studentConceptMasteryRepository);

        StudentRiskProfile profile = analyzer.analyze(1L);

        assertThat(profile.indicators()).isEmpty();
        assertThat(profile.atRisk()).isFalse();
    }

    @Test
    void manyWeakConceptsTriggersKnowledgeGapsIndicator() {
        when(learningAnalyticsService.preview(2L)).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(2L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(studentConceptMasteryRepository.findByStudentId(2L)).thenReturn(List.of(
                weakConcept(1L), weakConcept(2L), weakConcept(3L)));

        StudentRiskAnalyzer analyzer = new StudentRiskAnalyzer(learningAnalyticsService, goalLearningPathService,
                studentConceptMasteryRepository);

        StudentRiskProfile profile = analyzer.analyze(2L);

        assertThat(profile.indicators()).extracting(StudentRiskIndicator::category).contains("KNOWLEDGE_GAPS");
    }

    private static StudentConceptMastery weakConcept(Long conceptId) {
        StudentConceptMastery m = new StudentConceptMastery();
        m.setConceptId(conceptId);
        m.setMasteryScore(0.3);
        m.setAttempts(2);
        return m;
    }
}
