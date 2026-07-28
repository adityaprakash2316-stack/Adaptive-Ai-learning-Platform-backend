package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecommendationFactoryTest {

    private final RecommendationFactory factory = new RecommendationFactory();

    private RecommendationContext context() {
        return new RecommendationContext(1L, "VISUAL", "MODERATE", "BALANCED", "GUIDED", "VISUAL", "WEEKLY", "MIXED",
                "COLLABORATIVE", "STEADY", 0.5, "VISUAL", 0.0, 0.0, 0.0, null, List.of("Arrays"),
                List.of("Recursion"), List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    private RecommendationProfile profile(RecommendationScore.Band scoreBand) {
        double value = switch (scoreBand) {
            case LOW -> 0.2;
            case MEDIUM -> 0.5;
            case HIGH -> 0.9;
        };
        TopicRecommendationGenerator.Result topics = new TopicRecommendationGenerator.Result(
                List.of(new TopicRecommendationGenerator.Item(TopicRecommendationGenerator.Type.NEXT_CONCEPT,
                        "Arrays", "reason", RecommendationScore.of(value))),
                RecommendationConfidence.of(value));
        PracticeRecommendationGenerator.Result practice = new PracticeRecommendationGenerator.Result(
                List.of(new PracticeRecommendationGenerator.Item(PracticeRecommendationGenerator.Type.PRACTICE_EXERCISE,
                        "Practice", "reason", RecommendationScore.of(value))),
                RecommendationConfidence.of(value));
        RevisionRecommendationGenerator.Result revision = new RevisionRecommendationGenerator.Result(
                List.of(new RevisionRecommendationGenerator.Item(RevisionRecommendationGenerator.Type.REVISION_SCHEDULE,
                        "WEEKLY", "reason", RecommendationScore.of(value))),
                RecommendationConfidence.of(value));
        ResourceRecommendationGenerator.Result resources = new ResourceRecommendationGenerator.Result(
                List.of(new ResourceRecommendationGenerator.Item(ResourceRecommendationGenerator.Type.NOTES,
                        "Notes", "reason", RecommendationScore.of(value))),
                RecommendationConfidence.of(value));

        return new RecommendationProfile(topics, practice, revision, resources, RecommendationScore.of(value),
                RecommendationConfidence.of(value), List.of());
    }

    @Test
    void buildProducesHighPriorityForHighScoreBand() {
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile(RecommendationScore.Band.HIGH));

        RecommendationResult result = factory.build(1L, context(), outcome);

        assertThat(result.priority()).isEqualTo(RecommendationResult.Priority.HIGH);
    }

    @Test
    void buildProducesLowPriorityForLowScoreBand() {
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile(RecommendationScore.Band.LOW));

        RecommendationResult result = factory.build(1L, context(), outcome);

        assertThat(result.priority()).isEqualTo(RecommendationResult.Priority.LOW);
    }

    @Test
    void buildPopulatesRecommendationIdAndStudentId() {
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile(RecommendationScore.Band.MEDIUM));

        RecommendationResult result = factory.build(7L, context(), outcome);

        assertThat(result.recommendationId()).startsWith("recommendation-7-");
        assertThat(result.studentId()).isEqualTo(7L);
    }

    @Test
    void buildCopiesGeneratorItemsIntoResultLists() {
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile(RecommendationScore.Band.MEDIUM));

        RecommendationResult result = factory.build(1L, context(), outcome);

        assertThat(result.recommendedTopics()).hasSize(1);
        assertThat(result.recommendedPractice()).hasSize(1);
        assertThat(result.recommendedRevision()).hasSize(1);
        assertThat(result.recommendedResources()).hasSize(1);
    }

    @Test
    void buildRejectsNullArguments() {
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile(RecommendationScore.Band.MEDIUM));

        assertThatThrownBy(() -> factory.build(null, context(), outcome)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, null, outcome)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, context(), null)).isInstanceOf(NullPointerException.class);
    }
}
