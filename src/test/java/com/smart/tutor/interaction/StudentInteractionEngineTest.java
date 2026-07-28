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
 * Unit tests for {@link StudentInteractionEngine} (Chapter 10D -- Student Interaction Engine,
 * "Interaction Engine Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link StudentInteractionEngine#evaluate(InteractionContext)} delegates entirely to
 * {@link InteractionManager#process(InteractionContext)} and repackages the resulting {@link
 * InteractionDecision} into an {@link StudentInteractionEngine.Outcome} unchanged -- mirroring
 * {@code LessonDeliveryEngineTest}'s shape from Chapter 10C. {@link InteractionManager} is
 * mocked, since this class is a pure, stateless coordinator with no logic of its own to verify
 * beyond the delegation itself.
 */
@ExtendWith(MockitoExtension.class)
class StudentInteractionEngineTest {

    @Mock
    private InteractionManager interactionManager;

    private StudentInteractionEngine engine;

    @BeforeEach
    void setUp() {
        engine = new StudentInteractionEngine(interactionManager);
    }

    private InteractionContext sampleContext() {
        return InteractionContext.of("tutor-1", 10L, 20L, 1, LessonType.CONCEPT_INTRODUCTION,
                TutorStatus.RUNNING, "42", false, 3000L, 1, "42", null, InteractionState.initial());
    }

    @Test
    void evaluateDelegatesToInteractionManager() {
        InteractionContext context = sampleContext();
        InteractionEvaluation evaluation = new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT, InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.9), InteractionScore.of(0.9), InteractionScore.of(1.0),
                InteractionScore.of(1.0), InteractionScore.of(0.95));
        InteractionState nextState = InteractionState.initial().withInteraction(
                InteractionEvaluation.CorrectnessLevel.CORRECT, 0.95);
        InteractionSummary summary = InteractionSummary.of("Correct answer, high confidence.");
        InteractionDecision decision = new InteractionDecision(evaluation, summary, nextState);
        when(interactionManager.process(context)).thenReturn(decision);

        StudentInteractionEngine.Outcome outcome = engine.evaluate(context);

        assertThat(outcome.state()).isEqualTo(nextState);
        assertThat(outcome.evaluation()).isEqualTo(evaluation);
        assertThat(outcome.summary()).isEqualTo(summary);
        verify(interactionManager).process(context);
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> engine.evaluate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullState() {
        InteractionSummary summary = InteractionSummary.of("headline");
        assertThatThrownBy(() -> new StudentInteractionEngine.Outcome(null, null, summary))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullSummary() {
        InteractionState state = InteractionState.initial();
        assertThatThrownBy(() -> new StudentInteractionEngine.Outcome(state, null, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeAllowsNullEvaluationForTerminalCarryOver() {
        InteractionState state = InteractionState.initial().withPhase(InteractionState.InteractionPhase.COMPLETED);
        InteractionSummary summary = InteractionSummary.of("Session has ended.");

        StudentInteractionEngine.Outcome outcome = new StudentInteractionEngine.Outcome(state, null, summary);

        assertThat(outcome.evaluation()).isNull();
    }
}
