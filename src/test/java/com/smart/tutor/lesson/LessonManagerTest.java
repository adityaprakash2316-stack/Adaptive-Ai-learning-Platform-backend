package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.lesson.LessonManager.LessonDecision;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link LessonManager} (Chapter 10C -- Lesson Delivery Engine, "Lesson Manager
 * Tests" category from the chapter brief's TESTING section).
 *
 * <p>Exercises every branch of {@link LessonManager#decide(LessonContext)} against the structural
 * signals it is written to react to -- {@code TutorStatus}, checkpoint flags, stage changes, and
 * {@code ExecutionAction} names -- confirming the class never reaches past those fields, per the
 * chapter brief's IMPORTANT section boundary. Mirrors {@code DialogueManagerTest}'s
 * branch-by-branch coverage style from Chapter 10B.
 */
class LessonManagerTest {

    private final LessonManager manager = new LessonManager();

    private LessonStep step(int number, String action, String stage) {
        return new LessonStep(number, action, stage, "description", "objective", "outcome", 5);
    }

    private LessonContext context(LessonStep step, int totalSteps, TutorStatus status, boolean checkpoint,
                                   boolean blocking, LessonState state) {
        return new LessonContext("tutor-1", 10L, 20L, step, totalSteps, status, checkpoint, blocking, state);
    }

    @Test
    void introductionActionProducesConceptIntroduction() {
        LessonContext context = context(step(1, "INTRODUCTION", "OPENING"), 5, TutorStatus.RUNNING,
                false, false, LessonState.initial());

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.CONCEPT_INTRODUCTION);
        assertThat(decision.nextState().deliveryCount()).isEqualTo(1);
    }

    @Test
    void conceptExplanationActionProducesTheoryExplanationWhenStageUnchanged() {
        LessonState afterFirst = LessonState.initial().withDelivery(LessonType.THEORY_EXPLANATION, 1, "INSTRUCTION");
        LessonContext context = context(step(2, "CONCEPT_EXPLANATION", "INSTRUCTION"), 5, TutorStatus.RUNNING,
                false, false, afterFirst);

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.THEORY_EXPLANATION);
    }

    @Test
    void exampleActionProducesWorkedExample() {
        LessonState afterFirst = LessonState.initial().withDelivery(LessonType.THEORY_EXPLANATION, 2, "INSTRUCTION");
        LessonContext context = context(step(3, "EXAMPLE", "INSTRUCTION"), 5, TutorStatus.RUNNING,
                false, false, afterFirst);

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.WORKED_EXAMPLE);
    }

    @Test
    void practiceActionProducesPracticeInstructionWhenStageUnchanged() {
        LessonState afterFirst = LessonState.initial().withDelivery(LessonType.PRACTICE_INSTRUCTION, 3, "PRACTICE");
        LessonContext context = context(step(4, "PRACTICE", "PRACTICE"), 5, TutorStatus.RUNNING,
                false, false, afterFirst);

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.PRACTICE_INSTRUCTION);
    }

    @Test
    void stageChangeIntoPracticeProducesLessonTransitionInstead() {
        LessonState afterFirst = LessonState.initial().withDelivery(LessonType.WORKED_EXAMPLE, 3, "INSTRUCTION");
        LessonContext context = context(step(4, "PRACTICE", "PRACTICE"), 5, TutorStatus.RUNNING,
                false, false, afterFirst);

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.LESSON_TRANSITION);
        assertThat(decision.sequence().stageChanged()).isTrue();
    }

    @Test
    void revisionActionProducesRevisionSummaryWhenStageUnchanged() {
        LessonState afterFirst = LessonState.initial().withDelivery(LessonType.ASSESSMENT_PREPARATION, 4, "ASSESSMENT");
        LessonContext context = context(step(5, "REVISION", "ASSESSMENT"), 5, TutorStatus.RUNNING,
                false, false, afterFirst);

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.REVISION_SUMMARY);
    }

    @Test
    void blockingCheckpointProducesAssessmentPreparation() {
        LessonContext context = context(step(2, "PRACTICE", "PRACTICE"), 5, TutorStatus.RUNNING,
                true, true, LessonState.initial().withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "PRACTICE"));

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.ASSESSMENT_PREPARATION);
    }

    @Test
    void nonBlockingCheckpointAlsoProducesAssessmentPreparation() {
        LessonContext context = context(step(2, "PRACTICE", "PRACTICE"), 5, TutorStatus.RUNNING,
                true, false, LessonState.initial().withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "PRACTICE"));

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.ASSESSMENT_PREPARATION);
    }

    @Test
    void terminalTutorStatusProducesSessionCompletion() {
        LessonContext context = context(step(5, "SESSION_COMPLETION", "CLOSING"), 5, TutorStatus.COMPLETED,
                false, false, LessonState.initial().withDelivery(LessonType.REVISION_SUMMARY, 4, "CLOSING"));

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.SESSION_COMPLETION);
        assertThat(decision.nextState().isTerminal()).isTrue();
    }

    @Test
    void cancelledStatusIsAlsoTerminal() {
        LessonContext context = context(step(3, "PRACTICE", "PRACTICE"), 5, TutorStatus.CANCELLED,
                false, false, LessonState.initial().withDelivery(LessonType.WORKED_EXAMPLE, 2, "INSTRUCTION"));

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.SESSION_COMPLETION);
    }

    @Test
    void stageChangeAfterFirstStepProducesLessonTransition() {
        LessonState afterFirst = LessonState.initial().withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "OPENING");
        LessonContext context = context(step(2, "CONCEPT_EXPLANATION", "INSTRUCTION"), 5, TutorStatus.RUNNING,
                false, false, afterFirst);

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.LESSON_TRANSITION);
        assertThat(decision.sequence().stageChanged()).isTrue();
    }

    @Test
    void firstStepNeverCountsAsStageChangeEvenWithNoPreviousStage() {
        LessonContext context = context(step(1, "INTRODUCTION", "OPENING"), 5, TutorStatus.RUNNING,
                false, false, LessonState.initial());

        LessonDecision decision = manager.decide(context);

        assertThat(decision.lessonType()).isEqualTo(LessonType.CONCEPT_INTRODUCTION);
    }

    @Test
    void actionToLessonTypeIsExhaustiveAndCoversAllTwelveActions() {
        assertThat(manager.actionToLessonType("INTRODUCTION")).isEqualTo(LessonType.CONCEPT_INTRODUCTION);
        assertThat(manager.actionToLessonType("CONCEPT_EXPLANATION")).isEqualTo(LessonType.THEORY_EXPLANATION);
        assertThat(manager.actionToLessonType("TEACHING_METHOD")).isEqualTo(LessonType.CODE_WALKTHROUGH);
        assertThat(manager.actionToLessonType("EXAMPLE")).isEqualTo(LessonType.WORKED_EXAMPLE);
        assertThat(manager.actionToLessonType("PRACTICE")).isEqualTo(LessonType.PRACTICE_INSTRUCTION);
        assertThat(manager.actionToLessonType("DIFFICULTY_PROGRESSION")).isEqualTo(LessonType.VISUAL_ILLUSTRATION);
        assertThat(manager.actionToLessonType("KNOWLEDGE_CHECK")).isEqualTo(LessonType.ASSESSMENT_PREPARATION);
        assertThat(manager.actionToLessonType("MINI_ASSESSMENT")).isEqualTo(LessonType.ASSESSMENT_PREPARATION);
        assertThat(manager.actionToLessonType("CONFIDENCE_CHECK")).isEqualTo(LessonType.ASSESSMENT_PREPARATION);
        assertThat(manager.actionToLessonType("REVISION")).isEqualTo(LessonType.REVISION_SUMMARY);
        assertThat(manager.actionToLessonType("FEEDBACK_CHECKPOINT")).isEqualTo(LessonType.LESSON_TRANSITION);
        assertThat(manager.actionToLessonType("SESSION_COMPLETION")).isEqualTo(LessonType.SESSION_COMPLETION);
    }

    @Test
    void actionToLessonTypeFallsBackToTheoryExplanationForUnknownAction() {
        assertThat(manager.actionToLessonType("SOMETHING_NEW")).isEqualTo(LessonType.THEORY_EXPLANATION);
        assertThat(manager.actionToLessonType(null)).isEqualTo(LessonType.THEORY_EXPLANATION);
    }

    @Test
    void decideRejectsNullContext() {
        assertThatThrownBy(() -> manager.decide(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void lessonDecisionRejectsNullFields() {
        LessonSequence sequence = new LessonSequence(1, 5, "OPENING", false);
        LessonState state = LessonState.initial();
        assertThatThrownBy(() -> new LessonDecision(null, sequence, state))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new LessonDecision(LessonType.CONCEPT_INTRODUCTION, null, state))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new LessonDecision(LessonType.CONCEPT_INTRODUCTION, sequence, null))
                .isInstanceOf(NullPointerException.class);
    }
}
