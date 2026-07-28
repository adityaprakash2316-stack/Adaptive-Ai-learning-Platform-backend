package com.smart.tutor.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningAnalyticsManagerTest {

    @Mock
    private LearningAnalyticsAnalyzer analyzer;

    private LearningAnalyticsManager manager;

    @BeforeEach
    void setUp() {
        manager = new LearningAnalyticsManager(analyzer);
    }

    private LearningAnalyticsContext context() {
        return new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of());
    }

    private LearningAnalyticsResult result() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("metric", List.of());
        LearningAnalyticsScore score = LearningAnalyticsScore.of(0.5);
        return new LearningAnalyticsResult(
                new LearningVelocityAnalyzer.Result(score, trend, 1.0),
                new MasteryProgressAnalyzer.Result(score, trend, Map.of()),
                new EngagementAnalyzer.Result(score, trend, 1.0),
                new AccuracyAnalyzer.Result(score, trend, 1.0),
                new ConfidenceAnalyzer.Result(score, trend, 1.0),
                new RetentionAnalyzer.Result(score, trend, 0.0),
                Map.of(), List.of());
    }

    @Test
    void processDelegatesToAnalyzer() {
        LearningAnalyticsContext context = context();
        LearningAnalyticsResult result = result();
        when(analyzer.analyze(context)).thenReturn(result);

        LearningAnalyticsResult actual = manager.process(context);

        assertThat(actual).isSameAs(result);
        verify(analyzer).analyze(context);
    }

    @Test
    void processRejectsNullContext() {
        assertThatThrownBy(() -> manager.process(null)).isInstanceOf(NullPointerException.class);
    }
}
