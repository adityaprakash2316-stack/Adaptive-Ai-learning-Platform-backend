package com.smart.tutor.recommendation;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class RecommendationMetricsTest {

    private final RecommendationMetrics metrics = new RecommendationMetrics();

    private RecommendationProfile profile(double scoreValue, double confidenceValue, int topicCount,
                                           int practiceCount, int revisionCount, int resourceCount) {
        RecommendationScore score = RecommendationScore.of(scoreValue);
        RecommendationConfidence confidence = RecommendationConfidence.of(confidenceValue);
        TopicRecommendationGenerator.Item topicItem = new TopicRecommendationGenerator.Item(
                TopicRecommendationGenerator.Type.NEXT_CONCEPT, "Loops", "reason", score);
        PracticeRecommendationGenerator.Item practiceItem = new PracticeRecommendationGenerator.Item(
                PracticeRecommendationGenerator.Type.PRACTICE_EXERCISE, "title", "reason", score);
        RevisionRecommendationGenerator.Item revisionItem = new RevisionRecommendationGenerator.Item(
                RevisionRecommendationGenerator.Type.REVISION_SCHEDULE, "WEEKLY", "reason", score);
        ResourceRecommendationGenerator.Item resourceItem = new ResourceRecommendationGenerator.Item(
                ResourceRecommendationGenerator.Type.NOTES, "title", "reason", score);
        return new RecommendationProfile(
                new TopicRecommendationGenerator.Result(List.of(topicItem).subList(0, Math.min(1, topicCount)), confidence),
                new PracticeRecommendationGenerator.Result(List.of(practiceItem).subList(0, Math.min(1, practiceCount)), confidence),
                new RevisionRecommendationGenerator.Result(List.of(revisionItem).subList(0, Math.min(1, revisionCount)), confidence),
                new ResourceRecommendationGenerator.Result(List.of(resourceItem).subList(0, Math.min(1, resourceCount)), confidence),
                score, confidence, List.of());
    }

    @Test
    void snapshotReturnsZeroedValuesBeforeAnyRecordCall() {
        RecommendationMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalRecommendationsGenerated()).isZero();
        assertThat(snapshot.averageScore()).isZero();
        assertThat(snapshot.averageConfidence()).isZero();
    }

    @Test
    void recordRecommendationGeneratedAccumulatesTotalsAndAverages() {
        metrics.recordRecommendationGenerated(profile(0.8, 0.8, 1, 1, 1, 1));
        metrics.recordRecommendationGenerated(profile(0.4, 0.4, 1, 0, 1, 0));

        RecommendationMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalRecommendationsGenerated()).isEqualTo(2);
        assertThat(snapshot.averageScore()).isCloseTo(0.6, within(0.001));
        assertThat(snapshot.averageConfidence()).isCloseTo(0.6, within(0.001));
        assertThat(snapshot.totalTopicsGenerated()).isEqualTo(2);
        assertThat(snapshot.totalPracticeGenerated()).isEqualTo(1);
        assertThat(snapshot.totalRevisionGenerated()).isEqualTo(2);
        assertThat(snapshot.totalResourcesGenerated()).isEqualTo(1);
    }
}
