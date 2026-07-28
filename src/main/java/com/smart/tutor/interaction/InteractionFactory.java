package com.smart.tutor.interaction;

import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

/**
 * Interaction Factory (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Chapter brief CREATE PACKAGE item 21 -- the single assembly call site {@link
 * InteractionResult}'s own docs forecast, mirroring {@link com.smart.tutor.lesson.LessonFactory}
 * exactly from Chapter 10C: assembles the final {@link InteractionResult} from an already-decided
 * {@link InteractionManager.InteractionDecision} (or its unpacked evaluation/state/summary
 * triple) and the {@link InteractionContext} it was computed for. {@link InteractionService} is
 * the only expected caller -- every other class in this package that needs an {@link
 * InteractionResult} receives an already-built one.
 *
 * <p>{@code interactionId} is deliberately deterministic ({@code "interaction-" + tutorSessionId
 * + "-" + interactionCount}) rather than a random {@link UUID} -- one interaction ID per
 * evaluated response per session, mirroring {@link com.smart.tutor.lesson.LessonFactory}'s own
 * deterministic {@code lessonId} scheme ({@code "lesson-" + tutorSessionId + "-" +
 * currentExecutionStep}) from Chapter 10C. {@code interactionCount} is read off the
 * already-advanced {@link InteractionState} passed in (i.e. {@code
 * InteractionManager.InteractionDecision#nextState()}), so the ID reflects the position this
 * response now occupies on its track, not the position before it was evaluated.
 */
@Component
public class InteractionFactory {

    /**
     * Builds the {@link InteractionResult} for one evaluated response. {@code evaluation} must
     * be non-null -- {@link InteractionService} is responsible for substituting a zero-value
     * evaluation for the one terminal carry-over case where {@link InteractionManager} produces
     * none (see {@code InteractionManager.InteractionDecision#evaluation()}), exactly as it does
     * today, so this factory itself never has to guess at a stand-in value.
     */
    public InteractionResult build(InteractionContext context, InteractionEvaluation evaluation,
                                    InteractionState advancedState, InteractionSummary summary) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(evaluation, "evaluation");
        Objects.requireNonNull(advancedState, "advancedState");
        Objects.requireNonNull(summary, "summary");

        String interactionId = "interaction-" + context.tutorSessionId() + "-" + advancedState.interactionCount();

        return InteractionResult.of(
                interactionId,
                evaluation,
                context.currentExecutionStep(),
                context.currentLessonType(),
                summary,
                context.studentId(),
                context.sessionId());
    }
}
