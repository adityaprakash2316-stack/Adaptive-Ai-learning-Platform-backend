package com.smart.tutor.insights;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class LearningTrendAnalyzerTest {

    private final LearningTrendAnalyzer analyzer = new LearningTrendAnalyzer();

    @Test
    void narratesImprovingTrend() {
        InsightsContext context = new InsightsContext(1L, InsightsTestFixtures.analyticsReport(),
                InsightsTestFixtures.learningPathResult(), InsightsTestFixtures.recommendationResult(),
                InsightsTestFixtures.personalizationProfile(), List.of(), Map.of(), Map.of(), List.of());

        LearningTrendInsight result = analyzer.analyze(context);

        assertThat(result.trends()).isNotEmpty();
        assertThat(result.narrative()).isNotBlank();
    }
}
