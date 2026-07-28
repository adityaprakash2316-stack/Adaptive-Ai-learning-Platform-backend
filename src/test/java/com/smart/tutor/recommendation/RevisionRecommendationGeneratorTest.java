package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RevisionRecommendationGeneratorTest {

    private final RevisionRecommendationGenerator generator = new RevisionRecommendationGenerator();

    private RecommendationContext context(String revisionFrequency, double studyFrequency,
                                           LearningAnalyticsScore.Band engagementBand) {
        return new RecommendationContext(1L, "VISUAL", "MODERATE", "BALANCED", "GUIDED", "VISUAL", revisionFrequency,
                "MIXED", "COLLABORATIVE", "STEADY", 0.5, "VISUAL", 0.0, 0.0, studyFrequency, null, List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, engagementBand, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void lowEngagementAlwaysYieldsDailySchedule() {
        RevisionRecommendationGenerator.Result result = generator.generate(
                context("RARE", 5.0, LearningAnalyticsScore.Band.LOW));

        RevisionRecommendationGenerator.Item scheduleItem = result.items().stream()
                .filter(item -> item.type() == RevisionRecommendationGenerator.Type.REVISION_SCHEDULE)
                .findFirst().orElseThrow();
        assertThat(scheduleItem.value()).isEqualTo("DAILY");
    }

    @Test
    void frequentRevisionPreferenceYieldsDailyScheduleWhenEngagementIsNotLow() {
        RevisionRecommendationGenerator.Result result = generator.generate(
                context("FREQUENT", 5.0, LearningAnalyticsScore.Band.MEDIUM));

        RevisionRecommendationGenerator.Item scheduleItem = result.items().stream()
                .filter(item -> item.type() == RevisionRecommendationGenerator.Type.REVISION_SCHEDULE)
                .findFirst().orElseThrow();
        assertThat(scheduleItem.value()).isEqualTo("DAILY");
    }

    @Test
    void lowStudyFrequencySuggestsGettingStarted() {
        RevisionRecommendationGenerator.Result result = generator.generate(
                context("WEEKLY", 0.0, LearningAnalyticsScore.Band.MEDIUM));

        RevisionRecommendationGenerator.Item practiceItem = result.items().stream()
                .filter(item -> item.type() == RevisionRecommendationGenerator.Type.PRACTICE_FREQUENCY)
                .findFirst().orElseThrow();
        assertThat(practiceItem.value()).isEqualTo("GET_STARTED");
    }

    @Test
    void healthyStudyFrequencySuggestsMaintainFrequency() {
        RevisionRecommendationGenerator.Result result = generator.generate(
                context("WEEKLY", 4.0, LearningAnalyticsScore.Band.MEDIUM));

        RevisionRecommendationGenerator.Item practiceItem = result.items().stream()
                .filter(item -> item.type() == RevisionRecommendationGenerator.Type.PRACTICE_FREQUENCY)
                .findFirst().orElseThrow();
        assertThat(practiceItem.value()).isEqualTo("MAINTAIN_FREQUENCY");
    }

    @Test
    void alwaysReturnsExactlyTwoItems() {
        RevisionRecommendationGenerator.Result result = generator.generate(
                context("WEEKLY", 2.0, LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.items()).hasSize(2);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> generator.generate(null)).isInstanceOf(NullPointerException.class);
    }
}
