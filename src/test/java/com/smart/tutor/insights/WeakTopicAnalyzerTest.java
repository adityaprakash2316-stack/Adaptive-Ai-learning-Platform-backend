package com.smart.tutor.insights;

import com.smart.tutor.model.StudentConceptMastery;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class WeakTopicAnalyzerTest {

    private final WeakTopicAnalyzer analyzer = new WeakTopicAnalyzer();

    @Test
    void filtersAttemptedConceptsBelowThresholdAscending() {
        StudentConceptMastery weak1 = mastery(1L, 0.3, 4);
        StudentConceptMastery weak2 = mastery(2L, 0.1, 2);
        StudentConceptMastery strong = mastery(3L, 0.9, 5);
        StudentConceptMastery untouched = mastery(4L, 0.0, 0);

        InsightsContext context = context(List.of(weak1, weak2, strong, untouched));

        List<TopicInsight> result = analyzer.analyze(context, 10);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).conceptId()).isEqualTo(2L);
        assertThat(result.get(1).conceptId()).isEqualTo(1L);
    }

    @Test
    void respectsLimit() {
        InsightsContext context = context(List.of(mastery(1L, 0.1, 1), mastery(2L, 0.2, 1), mastery(3L, 0.3, 1)));
        assertThat(analyzer.analyze(context, 2)).hasSize(2);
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
