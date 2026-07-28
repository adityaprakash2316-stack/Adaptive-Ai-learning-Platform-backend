package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PracticeRecommendationGeneratorTest {

    private final PracticeRecommendationGenerator generator = new PracticeRecommendationGenerator();

    private RecommendationContext context(String learningStyle, double averageHintUsage,
                                           LearningAnalyticsScore.Band masteryBand,
                                           LearningAnalyticsScore.Band accuracyBand) {
        return new RecommendationContext(1L, learningStyle, "MODERATE", "BALANCED", "GUIDED", "VISUAL", "WEEKLY",
                "MIXED", "COLLABORATIVE", "STEADY", 0.5, "VISUAL", averageHintUsage, 0.0, 0.0, null, List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                masteryBand, LearningAnalyticsScore.Band.MEDIUM, accuracyBand, 0);
    }

    @Test
    void lowAccuracyProducesPracticeExercise() {
        PracticeRecommendationGenerator.Result result = generator.generate(
                context("INTERACTIVE", 0.0, LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.LOW));

        assertThat(result.items()).extracting(PracticeRecommendationGenerator.Item::type)
                .contains(PracticeRecommendationGenerator.Type.PRACTICE_EXERCISE);
    }

    @Test
    void highHintUsageProducesRevisionExercise() {
        PracticeRecommendationGenerator.Result result = generator.generate(
                context("INTERACTIVE", 3.0, LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).extracting(PracticeRecommendationGenerator.Item::type)
                .contains(PracticeRecommendationGenerator.Type.REVISION_EXERCISE);
    }

    @Test
    void highMasteryProducesCodingChallenge() {
        PracticeRecommendationGenerator.Result result = generator.generate(
                context("INTERACTIVE", 0.0, LearningAnalyticsScore.Band.HIGH, LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).extracting(PracticeRecommendationGenerator.Item::type)
                .contains(PracticeRecommendationGenerator.Type.CODING_CHALLENGE);
    }

    @Test
    void projectBasedStyleProducesMiniProject() {
        PracticeRecommendationGenerator.Result result = generator.generate(
                context("PROJECT_BASED", 0.0, LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).extracting(PracticeRecommendationGenerator.Item::type)
                .contains(PracticeRecommendationGenerator.Type.MINI_PROJECT);
    }

    @Test
    void neutralContextFallsBackToStandardPracticeExercise() {
        PracticeRecommendationGenerator.Result result = generator.generate(
                context("INTERACTIVE", 0.0, LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).type()).isEqualTo(PracticeRecommendationGenerator.Type.PRACTICE_EXERCISE);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> generator.generate(null)).isInstanceOf(NullPointerException.class);
    }
}
