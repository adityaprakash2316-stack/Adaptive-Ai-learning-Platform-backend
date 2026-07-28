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
class GoalLearningPathManagerTest {
    @Mock
    private GoalLearningPathAnalyzer analyzer;
    @Mock
    private LearningPathContext context;
    @Mock
    private GoalRecommendation recommendation;
    private GoalLearningPathManager manager;
    @BeforeEach
    void setUp() {
        manager = new GoalLearningPathManager(analyzer);
    }
    @Test
    void processDelegatesToAnalyzer() {
        when(analyzer.analyze(context)).thenReturn(recommendation);
        GoalRecommendation actual = manager.process(context);
        assertThat(actual).isSameAs(recommendation);
        verify(analyzer).analyze(context);
    }
    @Test
    void processRejectsNullContext() {
        assertThatThrownBy(() -> manager.process(null)).isInstanceOf(NullPointerException.class);
    }
}
