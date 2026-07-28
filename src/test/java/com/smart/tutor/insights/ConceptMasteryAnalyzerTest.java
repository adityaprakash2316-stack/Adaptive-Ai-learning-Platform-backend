package com.smart.tutor.insights;

import com.smart.tutor.model.StudentConceptMastery;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ConceptMasteryAnalyzerTest {

    private final ConceptMasteryAnalyzer analyzer = new ConceptMasteryAnalyzer();

    @Test
    void ordersAllConceptsDescendingByMastery() {
        StudentConceptMastery low = mastery(1L, 0.2, 3);
        StudentConceptMastery high = mastery(2L, 0.9, 5);

        InsightsContext context = new InsightsContext(1L, InsightsTestFixtures.analyticsReport(),
                InsightsTestFixtures.learningPathResult(), InsightsTestFixtures.recommendationResult(),
                InsightsTestFixtures.personalizationProfile(), List.of(low, high), Map.of(), Map.of(), List.of());

        List<TopicInsight> result = analyzer.analyze(context);

        assertThat(result).extracting(TopicInsight::conceptId).containsExactly(2L, 1L);
    }

    @Test
    void buildsDistributionByMasteryLevel() {
        StudentConceptMastery mastered = mastery(1L, 0.95, 5);
        StudentConceptMastery weak = mastery(2L, 0.2, 2);

        InsightsContext context = new InsightsContext(1L, InsightsTestFixtures.analyticsReport(),
                InsightsTestFixtures.learningPathResult(), InsightsTestFixtures.recommendationResult(),
                InsightsTestFixtures.personalizationProfile(), List.of(mastered, weak), Map.of(), Map.of(), List.of());

        Map<TopicInsight.MasteryLevel, Long> distribution = analyzer.distribution(context);

        assertThat(distribution.get(TopicInsight.MasteryLevel.MASTERED)).isEqualTo(1L);
        assertThat(distribution.get(TopicInsight.MasteryLevel.WEAK)).isEqualTo(1L);
    }

    private static StudentConceptMastery mastery(Long conceptId, double score, int attempts) {
        StudentConceptMastery m = new StudentConceptMastery();
        m.setConceptId(conceptId);
        m.setMasteryScore(score);
        m.setAttempts(attempts);
        return m;
    }
}
