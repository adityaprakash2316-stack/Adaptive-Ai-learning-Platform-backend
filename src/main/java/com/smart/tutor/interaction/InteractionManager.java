package com.smart.tutor.interaction;

import com.smart.tutor.adaptive.TutorStatus;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Interaction Manager (Chapter 10D -- Student Interaction Engine).
 *
 * <p>"Controls interaction flow" (chapter brief's RESPONSIBILITIES section). Sits directly above
 * {@link InteractionAnalyzer} the way {@code LessonManager} sits above {@code LessonRenderer} in
 * Chapter 10C: it asks {@link InteractionAnalyzer} to evaluate the response, builds the
 * human-readable {@link InteractionSummary} from that evaluation, and advances {@link
 * InteractionState} -- including the one piece of flow control this chapter is allowed to make on
 * its own: recognizing that the underlying {@code TutorSession} has reached a terminal {@link
 * TutorStatus}, and moving {@link InteractionState} to {@link
 * InteractionState.InteractionPhase#COMPLETED} accordingly. It never decides tutoring strategy,
 * never decides what lesson comes next, and never writes to Memory or the student's profile --
 * exactly the boundary the brief's IMPORTANT section draws.
 */
@Component
public class InteractionManager {

    private final InteractionAnalyzer analyzer;

    public InteractionManager(InteractionAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    /**
     * Evaluates {@code context}'s response and advances its {@link InteractionState} to reflect
     * the result. If {@link InteractionContext#tutorStatus()} is already terminal, no new
     * evaluation is performed on a blank/skip carry-over -- the state is simply moved to {@link
     * InteractionState.InteractionPhase#COMPLETED} and the caller's existing evaluation history
     * stands. {@link StudentInteractionEngine} is expected to call this exactly once per response.
     */
    public InteractionDecision process(InteractionContext context) {
        Objects.requireNonNull(context, "context");

        if (isTerminalTutorStatus(context.tutorStatus()) && context.skipped()) {
            InteractionState completedState = context.interactionState().withPhase(
                    InteractionState.InteractionPhase.COMPLETED);
            InteractionSummary summary = InteractionSummary.of("Session has ended; no further interaction to "
                    + "evaluate.");
            return new InteractionDecision(null, summary, completedState);
        }

        InteractionEvaluation evaluation = analyzer.analyze(context);
        InteractionSummary summary = buildSummary(context, evaluation);

        InteractionState advanced = context.interactionState()
                .withInteraction(evaluation.correctness(), evaluation.overallScore().value());
        InteractionState nextState = isTerminalTutorStatus(context.tutorStatus())
                ? advanced.withPhase(InteractionState.InteractionPhase.COMPLETED)
                : advanced;

        return new InteractionDecision(evaluation, summary, nextState);
    }

    private InteractionSummary buildSummary(InteractionContext context, InteractionEvaluation evaluation) {
        String headline = switch (evaluation.correctness()) {
            case CORRECT -> "Correct answer, " + evaluation.confidence().level().name().toLowerCase()
                    + " confidence.";
            case INCORRECT -> "Incorrect answer, " + evaluation.confidence().level().name().toLowerCase()
                    + " confidence.";
            case PARTIAL -> "Response recorded, partial understanding.";
            case SKIPPED -> "Question skipped, no response provided.";
        };

        String keyObservation = null;
        int consecutiveIncorrect = context.interactionState().consecutiveIncorrect();
        if (evaluation.correctness() != InteractionEvaluation.CorrectnessLevel.CORRECT
                && consecutiveIncorrect >= 2) {
            keyObservation = (consecutiveIncorrect + 1) + " consecutive non-correct responses on this track.";
        }

        return keyObservation == null ? InteractionSummary.of(headline) : InteractionSummary.of(headline,
                keyObservation);
    }

    private static boolean isTerminalTutorStatus(TutorStatus status) {
        return status == TutorStatus.COMPLETED || status == TutorStatus.CANCELLED;
    }

    /**
     * One {@link #process(InteractionContext)} call's result: the {@link InteractionEvaluation}
     * produced ({@code null} only for the terminal-carry-over case above), the {@link
     * InteractionSummary} built from it, and the {@link InteractionState} interaction processing
     * now sits in. Bundled the same way {@code LessonManager.LessonDecision} bundles a lesson type
     * and state in Chapter 10C -- {@link StudentInteractionEngine} needs all three to build the
     * eventual {@link InteractionResult}.
     */
    public record InteractionDecision(InteractionEvaluation evaluation, InteractionSummary summary,
                                       InteractionState nextState) {

        public InteractionDecision {
            Objects.requireNonNull(summary, "summary");
            Objects.requireNonNull(nextState, "nextState");
        }
    }
}
