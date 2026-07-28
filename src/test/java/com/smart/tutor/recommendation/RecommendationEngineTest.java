package com.smart.tutor.recommendation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationEngineTest {

    @Mock
    private RecommendationManager manager;

    @Mock
    private RecommendationContext context;

    @Mock
    private RecommendationProfile profile;

    private RecommendationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new RecommendationEngine(manager);
    }

    @Test
    void generateWrapsManagerResultInOutcome() {
        when(manager.process(context)).thenReturn(profile);

        RecommendationEngine.Outcome outcome = engine.generate(context);

        assertThat(outcome.profile()).isSameAs(profile);
        verify(manager).process(context);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> engine.generate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullProfile() {
        assertThatThrownBy(() -> new RecommendationEngine.Outcome(null)).isInstanceOf(NullPointerException.class);
    }
}
