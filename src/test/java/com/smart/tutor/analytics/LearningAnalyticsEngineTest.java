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
class LearningAnalyticsEngineTest {

    @Mock
    private LearningAnalyticsManager manager;

    private LearningAnalyticsEngine engine;

    @BeforeEach
    void setUp() {
        engine = new LearningAnalyticsEngine(manager);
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
    void generateWrapsManagerResultInOutcome() {
        LearningAnalyticsContext context = context();
        LearningAnalyticsResult result = result();
        when(manager.process(context)).thenReturn(result);

        LearningAnalyticsEngine.Outcome outcome = engine.generate(context);

        assertThat(outcome.result()).isSameAs(result);
        verify(manager).process(context);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> engine.generate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullResult() {
        assertThatThrownBy(() -> new LearningAnalyticsEngine.Outcome(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("result");
    }
}
