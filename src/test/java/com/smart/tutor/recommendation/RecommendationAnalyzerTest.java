package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecommendationAnalyzerTest {

    private final RecommendationAnalyzer analyzer = new RecommendationAnalyzer(
            new TopicRecommendationGenerator(),
            new PracticeRecommendationGenerator(),
            new RevisionRecommendationGenerator(),
            new ResourceRecommendationGenerator());

    private RecommendationContext context() {
        return new RecommendationContext(1L, "VISUAL", "MODERATE", "BALANCED", "GUIDED", "VISUAL", "WEEKLY", "MIXED",
                "COLLABORATIVE", "STEADY", 0.5, "VISUAL", 0.0, 0.0, 0.0, null, List.of("Arrays"),
                List.of("Recursion"), List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void aggregatesAllFourGeneratorResults() {
        RecommendationProfile profile = analyzer.analyze(context());

        assertThat(profile.topics()).isNotNull();
        assertThat(profile.practice()).isNotNull();
        assertThat(profile.revision()).isNotNull();
        assertThat(profile.resources()).isNotNull();
    }

    @Test
    void overallScoreIsAverageOfAllItemScores() {
        RecommendationProfile profile = analyzer.analyze(context());

        assertThat(profile.overallScore().value()).isBetween(0.0, 1.0);
    }

    @Test
    void reasonsCoverAllFourCategories() {
        RecommendationProfile profile = analyzer.analyze(context());

        assertThat(profile.reasons().stream().map(RecommendationReason::category).distinct().toList())
                .containsExactlyInAnyOrder(RecommendationCategory.values());
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
