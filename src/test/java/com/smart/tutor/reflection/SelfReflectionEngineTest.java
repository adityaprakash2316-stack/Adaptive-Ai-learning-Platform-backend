package com.smart.tutor.reflection;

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
class SelfReflectionEngineTest {

    @Mock
    private SelfReflectionManager manager;

    private SelfReflectionEngine engine;

    @BeforeEach
    void setUp() {
        engine = new SelfReflectionEngine(manager);
    }

    @Test
    void generateDelegatesToManagerAndWrapsResultInOutcome() {
        ReflectionContext context = ReflectionTestFixtures.context(1L);
        DecisionEvaluator decisionEvaluator = new DecisionEvaluator(new RecommendationEvaluator(),
                new DifficultyEvaluator(), new LearningPathEvaluator(), new GoalAchievementEvaluator(),
                new StudentProgressEvaluator(), new LearningEffectivenessEvaluator());
        ReflectionResult result = decisionEvaluator.evaluate(context);
        when(manager.process(context)).thenReturn(result);

        SelfReflectionEngine.Outcome outcome = engine.generate(context);

        assertThat(outcome.result()).isSameAs(result);
        verify(manager).process(context);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> engine.generate(null)).isInstanceOf(NullPointerException.class);
    }
}
