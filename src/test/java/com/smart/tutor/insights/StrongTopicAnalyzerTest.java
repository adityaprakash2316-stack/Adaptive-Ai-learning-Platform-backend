package com.smart.tutor.insights;

import com.smart.tutor.model.StudentConceptMastery;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class StrongTopicAnalyzerTest {

    private final StrongTopicAnalyzer analyzer = new StrongTopicAnalyzer();

    @Test
    void filtersAttemptedConceptsAboveThresholdDescending() {
        StudentConceptMastery strong1 = mastery(1L, 0.8, 4);
        StudentConceptMastery strong2 = mastery(2L, 0.95, 6);
        StudentConceptMastery weak = mastery(3L, 0.3, 2);

        InsightsContext context = context(List.of(strong1, strong2, weak));

        List<TopicInsight> result = analyzer.analyze(context, 10);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).conceptId()).isEqualTo(2L);
        assertThat(result.get(1).conceptId()).isEqualTo(1L);
    }

    private static StudentConceptMastery mastery(Long conceptId, double score, int attempts) {
        StudentConceptMastery m = new StudentConceptMastery();
        m.setConceptId(conceptId);
        m.setMasteryScore(score);
        m.setAttempts(attempts);
        m.setLastPracticed(LocalDateTime.now());
        return m;
    }

    private static InsightsContext context(List<StudentConceptMastery> masteries) {
        return new InsightsContext(1L, InsightsTestFixtures.analyticsReport(), InsightsTestFixtures.learningPathResult(),
                InsightsTestFixtures.recommendationResult(), InsightsTestFixtures.personalizationProfile(),
                masteries, Map.of(), Map.of(), List.of());
    }
}
