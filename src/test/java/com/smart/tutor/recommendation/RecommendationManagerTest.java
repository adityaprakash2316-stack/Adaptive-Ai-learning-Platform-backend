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
class RecommendationManagerTest {

    @Mock
    private RecommendationAnalyzer analyzer;

    @Mock
    private RecommendationContext context;

    @Mock
    private RecommendationProfile profile;

    private RecommendationManager manager;

    @BeforeEach
    void setUp() {
        manager = new RecommendationManager(analyzer);
    }

    @Test
    void processDelegatesToAnalyzer() {
        when(analyzer.analyze(context)).thenReturn(profile);

        RecommendationProfile actual = manager.process(context);

        assertThat(actual).isSameAs(profile);
        verify(analyzer).analyze(context);
    }

    @Test
    void processRejectsNullContext() {
        assertThatThrownBy(() -> manager.process(null)).isInstanceOf(NullPointerException.class);
    }
}
