package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TopicRecommendationGeneratorTest {

    private final TopicRecommendationGenerator generator = new TopicRecommendationGenerator();

    private RecommendationContext context(List<String> strongConcepts, List<String> weakConcepts,
                                           LearningAnalyticsScore.Band masteryBand,
                                           LearningAnalyticsScore.Band accuracyBand) {
        return new RecommendationContext(1L, "VISUAL", "MODERATE", "BALANCED", "GUIDED", "VISUAL", "WEEKLY",
                "MIXED", "COLLABORATIVE", "STEADY", 0.5, "VISUAL", 0.0, 0.0, 0.0, null, strongConcepts, weakConcepts,
                List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM, masteryBand,
                LearningAnalyticsScore.Band.MEDIUM, accuracyBand, 0);
    }

    @Test
    void weakConceptsProduceRevisionTopicItems() {
        TopicRecommendationGenerator.Result result = generator.generate(
                context(List.of(), List.of("Loops", "Recursion"), LearningAnalyticsScore.Band.MEDIUM,
                        LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).hasSize(2);
        assertThat(result.items()).allMatch(item -> item.type() == TopicRecommendationGenerator.Type.REVISION_TOPIC);
        assertThat(result.items()).extracting(TopicRecommendationGenerator.Item::topic)
                .containsExactly("Loops", "Recursion");
    }

    @Test
    void strongConceptsWithHighMasteryAndAccuracyProduceAdvancedTopics() {
        TopicRecommendationGenerator.Result result = generator.generate(
                context(List.of("Arrays"), List.of(), LearningAnalyticsScore.Band.HIGH,
                        LearningAnalyticsScore.Band.HIGH));

        assertThat(result.items()).extracting(TopicRecommendationGenerator.Item::type)
                .contains(TopicRecommendationGenerator.Type.ADVANCED_TOPIC);
    }

    @Test
    void strongConceptsWithoutHighBandsDoNotProduceAdvancedTopics() {
        TopicRecommendationGenerator.Result result = generator.generate(
                context(List.of("Arrays"), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                        LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).noneMatch(item -> item.type() == TopicRecommendationGenerator.Type.ADVANCED_TOPIC);
    }

    @Test
    void noConceptsFallsBackToNextConcept() {
        TopicRecommendationGenerator.Result result = generator.generate(
                context(List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).type()).isEqualTo(TopicRecommendationGenerator.Type.NEXT_CONCEPT);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> generator.generate(null)).isInstanceOf(NullPointerException.class);
    }
}
