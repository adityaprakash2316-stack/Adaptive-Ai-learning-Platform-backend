package com.smart.tutor.interaction;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionManager.InteractionDecision;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link InteractionManager} (Chapter 10D -- Student Interaction Engine,
 * "Interaction Manager Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link InteractionManager#process(InteractionContext)} delegates grading to {@link
 * InteractionAnalyzer}, advances {@link InteractionState} via {@link
 * InteractionState#withInteraction}, and correctly recognizes the one piece of flow control this
 * chapter is allowed to make on its own: moving to {@link
 * InteractionState.InteractionPhase#COMPLETED} once the underlying {@code TutorSession} reaches a
 * terminal {@code TutorStatus}.
 */
@ExtendWith(MockitoExtension.class)
class InteractionManagerTest {

    @Mock
    private InteractionAnalyzer analyzer;

    private InteractionManager manager;

    @BeforeEach
    void setUp() {
        manager = new InteractionManager(analyzer);
    }

    private InteractionContext contextWith(TutorStatus status, boolean skipped, InteractionState state) {
        return InteractionContext.of("tutor-1", 10L, 20L, 1, LessonType.PRACTICE_INSTRUCTION,
                status, skipped ? "" : "42", skipped, 3000L, 1, "42", null, state);
    }

    @Test
    void processDelegatesGradingToAnalyzer() {
        InteractionContext context = contextWith(TutorStatus.RUNNING, false, InteractionState.initial());
        InteractionEvaluation evaluation = new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT, InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.9), InteractionScore.of(0.9), InteractionScore.of(1.0),
                InteractionScore.of(1.0), InteractionScore.of(0.95));
        when(analyzer.analyze(context)).thenReturn(evaluation);

        InteractionDecision decision = manager.process(context);

        assertThat(decision.evaluation()).isEqualTo(evaluation);
        assertThat(decision.nextState().lastCorrectness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.CORRECT);
        assertThat(decision.nextState().interactionCount()).isEqualTo(1);
        assertThat(decision.nextState().phase()).isEqualTo(InteractionState.InteractionPhase.ACTIVE);
        verify(analyzer).analyze(context);
    }

    @Test
    void processMovesToCompletedWhenUnderlyingSessionIsTerminal() {
        InteractionContext context = contextWith(TutorStatus.COMPLETED, false, InteractionState.initial());
        InteractionEvaluation evaluation = new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT, InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.9), InteractionScore.of(0.9), InteractionScore.of(1.0),
                InteractionScore.of(1.0), InteractionScore.of(0.95));
        when(analyzer.analyze(context)).thenReturn(evaluation);

        InteractionDecision decision = manager.process(context);

        assertThat(decision.nextState().phase()).isEqualTo(InteractionState.InteractionPhase.COMPLETED);
    }

    @Test
    void processHandlesTerminalCarryOverWithNoNewEvaluation() {
        InteractionState existingState = InteractionState.initial().withInteraction(
                InteractionEvaluation.CorrectnessLevel.CORRECT, 0.9);
        InteractionContext context = contextWith(TutorStatus.CANCELLED, true, existingState);

        InteractionDecision decision = manager.process(context);

        assertThat(decision.evaluation()).isNull();
        assertThat(decision.nextState().phase()).isEqualTo(InteractionState.InteractionPhase.COMPLETED);
        assertThat(decision.nextState().interactionCount()).isEqualTo(existingState.interactionCount());
    }

    @Test
    void processRejectsNullContext() {
        assertThatThrownBy(() -> manager.process(null)).isInstanceOf(NullPointerException.class);
    }
}
