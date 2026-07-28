package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.lesson.LessonManager.LessonDecision;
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
 * Unit tests for {@link LessonDeliveryEngine} (Chapter 10C -- Lesson Delivery Engine, "Lesson
 * Delivery Engine Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link LessonDeliveryEngine#deliver(LessonContext)} delegates the *decision* of
 * which {@link LessonType} applies to {@link LessonManager} and the *rendering* of the {@link
 * LessonContent} to {@link LessonRenderer}, in that order, and bundles both results into an
 * {@link LessonDeliveryEngine.Outcome} unchanged -- mirroring {@code ConversationEngineTest}'s
 * shape from Chapter 10B. Every collaborator is mocked, since this class is a pure, stateless
 * coordinator with no logic of its own to verify beyond the delegation itself.
 */
@ExtendWith(MockitoExtension.class)
class LessonDeliveryEngineTest {

    @Mock
    private LessonManager lessonManager;

    @Mock
    private LessonRenderer lessonRenderer;

    private LessonDeliveryEngine engine;

    @BeforeEach
    void setUp() {
        engine = new LessonDeliveryEngine(lessonManager, lessonRenderer);
    }

    private LessonContext sampleContext() {
        LessonStep step = new LessonStep(1, "INTRODUCTION", "OPENING", "description", "objective", "outcome", 5);
        return new LessonContext("tutor-1", 10L, 20L, step, 5, TutorStatus.RUNNING, false, false,
                LessonState.initial());
    }

    private LessonContent sampleContent(LessonState state) {
        LessonModule module = new LessonModule("objective", LessonExplanation.empty(), java.util.List.of(),
                java.util.List.of(), java.util.List.of(), "practice", 5, "STANDARD", "outcome");
        return LessonContent.of("lesson-tutor-1-1", LessonType.CONCEPT_INTRODUCTION, 1, module, 10L, 20L);
    }

    @Test
    void deliverDelegatesToLessonManagerThenLessonRenderer() {
        LessonContext context = sampleContext();
        LessonState nextState = LessonState.initial().withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "OPENING");
        LessonSequence sequence = new LessonSequence(1, 5, "OPENING", false);
        LessonDecision decision = new LessonDecision(LessonType.CONCEPT_INTRODUCTION, sequence, nextState);
        LessonContent content = sampleContent(nextState);
        when(lessonManager.decide(context)).thenReturn(decision);
        when(lessonRenderer.render(context, decision)).thenReturn(content);

        LessonDeliveryEngine.Outcome outcome = engine.deliver(context);

        assertThat(outcome.state()).isEqualTo(nextState);
        assertThat(outcome.content()).isEqualTo(content);
        verify(lessonManager).decide(context);
        verify(lessonRenderer).render(context, decision);
    }

    @Test
    void deliverRejectsNullContext() {
        assertThatThrownBy(() -> engine.deliver(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullState() {
        LessonContent content = sampleContent(LessonState.initial());
        assertThatThrownBy(() -> new LessonDeliveryEngine.Outcome(null, content))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullContent() {
        assertThatThrownBy(() -> new LessonDeliveryEngine.Outcome(LessonState.initial(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
