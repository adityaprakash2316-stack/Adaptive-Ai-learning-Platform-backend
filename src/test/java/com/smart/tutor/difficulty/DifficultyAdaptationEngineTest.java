package com.smart.tutor.difficulty;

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
class DifficultyAdaptationEngineTest {

    @Mock
    private DifficultyAdaptationManager manager;

    @Mock
    private DifficultyContext context;

    @Mock
    private DifficultyRecommendation recommendation;

    private DifficultyAdaptationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new DifficultyAdaptationEngine(manager);
    }

    @Test
    void adaptWrapsManagerResultInDifficultyResult() {
        when(manager.process(context)).thenReturn(recommendation);

        DifficultyResult result = engine.adapt(context);

        assertThat(result.recommendation()).isSameAs(recommendation);
        verify(manager).process(context);
    }

    @Test
    void adaptRejectsNullContext() {
        assertThatThrownBy(() -> engine.adapt(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void resultRejectsNullRecommendation() {
        assertThatThrownBy(() -> new DifficultyResult(null)).isInstanceOf(NullPointerException.class);
    }
}
