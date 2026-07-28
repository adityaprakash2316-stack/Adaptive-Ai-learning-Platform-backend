package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResourceRecommendationGeneratorTest {

    private final ResourceRecommendationGenerator generator = new ResourceRecommendationGenerator();

    private RecommendationContext context(String learningStyle, LearningAnalyticsScore.Band accuracyBand) {
        return new RecommendationContext(1L, learningStyle, "MODERATE", "BALANCED", "GUIDED", "VISUAL", "WEEKLY",
                "MIXED", "COLLABORATIVE", "STEADY", 0.5, "VISUAL", 0.0, 0.0, 0.0, null, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, accuracyBand, 0);
    }

    @Test
    void visualStyleRecommendsVideo() {
        ResourceRecommendationGenerator.Result result = generator.generate(
                context("VISUAL", LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).extracting(ResourceRecommendationGenerator.Item::type)
                .contains(ResourceRecommendationGenerator.Type.VIDEO);
    }

    @Test
    void textualStyleRecommendsNotes() {
        ResourceRecommendationGenerator.Result result = generator.generate(
                context("TEXTUAL", LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).extracting(ResourceRecommendationGenerator.Item::type)
                .contains(ResourceRecommendationGenerator.Type.NOTES);
    }

    @Test
    void projectBasedAndExampleDrivenStylesRecommendExamples() {
        ResourceRecommendationGenerator.Result projectResult = generator.generate(
                context("PROJECT_BASED", LearningAnalyticsScore.Band.MEDIUM));
        ResourceRecommendationGenerator.Result exampleResult = generator.generate(
                context("EXAMPLE_DRIVEN", LearningAnalyticsScore.Band.MEDIUM));

        assertThat(projectResult.items()).extracting(ResourceRecommendationGenerator.Item::type)
                .contains(ResourceRecommendationGenerator.Type.EXAMPLES);
        assertThat(exampleResult.items()).extracting(ResourceRecommendationGenerator.Item::type)
                .contains(ResourceRecommendationGenerator.Type.EXAMPLES);
    }

    @Test
    void interactiveStyleFallsBackToReferenceMaterial() {
        ResourceRecommendationGenerator.Result result = generator.generate(
                context("INTERACTIVE", LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).extracting(ResourceRecommendationGenerator.Item::type)
                .contains(ResourceRecommendationGenerator.Type.REFERENCE_MATERIAL);
    }

    @Test
    void lowAccuracyAddsSupplementaryArticle() {
        ResourceRecommendationGenerator.Result result = generator.generate(
                context("VISUAL", LearningAnalyticsScore.Band.LOW));

        assertThat(result.items()).extracting(ResourceRecommendationGenerator.Item::type)
                .contains(ResourceRecommendationGenerator.Type.ARTICLE);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> generator.generate(null)).isInstanceOf(NullPointerException.class);
    }
}
