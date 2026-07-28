package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WeakConceptAnalyzerTest {

    private final WeakConceptAnalyzer analyzer = new WeakConceptAnalyzer();

    private KnowledgeGapContext context(List<String> weakConcepts, List<String> recommendationWeakTopics,
                                         List<KnowledgeGapContext.InteractionSnapshot> interactions) {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                recommendationWeakTopics, "VISUAL", List.of(), weakConcepts, interactions, List.of(), List.of(),
                List.of(), LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void analyzeRanksWeakConceptsBySeverityDescending() {
        KnowledgeGapContext context = context(List.of("Recursion", "Loops"), List.of("Recursion"), List.of());

        WeakConceptAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).hasSize(2);
        assertThat(result.items().get(0).conceptName()).isEqualTo("Recursion");
        assertThat(result.items().get(0).severity().value())
                .isGreaterThanOrEqualTo(result.items().get(1).severity().value());
        assertThat(result.confidence().value()).isEqualTo(0.7);
    }

    @Test
    void analyzeBoostsSeverityForTopicsFlaggedByRecommendation() {
        KnowledgeGapContext plain = context(List.of("Recursion"), List.of(), List.of());
        KnowledgeGapContext flagged = context(List.of("Recursion"), List.of("Recursion"), List.of());

        WeakConceptAnalyzer.Result plainResult = analyzer.analyze(plain);
        WeakConceptAnalyzer.Result flaggedResult = analyzer.analyze(flagged);

        assertThat(flaggedResult.items().get(0).severity().value())
                .isGreaterThan(plainResult.items().get(0).severity().value());
    }

    @Test
    void analyzeReturnsEmptyWhenNoWeakConcepts() {
        KnowledgeGapContext context = context(List.of(), List.of(), List.of());

        WeakConceptAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
        assertThat(result.confidence().value()).isEqualTo(0.3);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
