package com.smart.tutor.learningpath;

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
class GoalLearningPathEngineTest {

    @Mock
    private GoalLearningPathManager manager;

    @Mock
    private LearningPathContext context;

    @Mock
    private GoalRecommendation recommendation;

    private GoalLearningPathEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GoalLearningPathEngine(manager);
    }

    @Test
    void planDelegatesToManagerAndReturnsRecommendation() {
        when(manager.process(context)).thenReturn(recommendation);

        GoalRecommendation result = engine.plan(context);

        assertThat(result).isSameAs(recommendation);
        verify(manager).process(context);
    }

    @Test
    void planRejectsNullContext() {
        assertThatThrownBy(() -> engine.plan(null)).isInstanceOf(NullPointerException.class);
    }
}
