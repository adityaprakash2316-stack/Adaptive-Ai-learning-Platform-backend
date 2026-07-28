package com.smart.tutor.feedback;
import org.springframework.stereotype.Component;
import java.util.Objects;
/**
 * Feedback Engine (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Coordinates feedback generation" (chapter brief's RESPONSIBILITIES section, and the box
 * directly below the Student Interaction Engine in the brief's HIGH LEVEL ARCHITECTURE diagram).
 * A pure, stateless coordinator -- mirrors {@code StudentInteractionEngine}'s role in Chapter
 * 10D: given a {@link ReflectionContext}, it delegates the entire reflect-and-generate pass to
 * {@link FeedbackManager} and holds no state of its own between calls. Persistence, metrics, and
 * final assembly are {@link FeedbackService}'s and {@link FeedbackFactory}'s jobs, exactly the
 * way {@code InteractionService} wraps the pure {@code StudentInteractionEngine} with exactly
 * those same concerns in Chapter 10D.
 *
 * <p>Per the brief's INPUT section, this class -- and everything it calls -- never reaches past
 * {@link ReflectionContext} into the Prediction Engine, Reasoning Engine, Learning Diagnosis,
 * Strategy Selection, Execution Planning, Memory, or Knowledge Graph; everything one feedback
 * generation needs already lives on the {@link ReflectionContext} passed in, which was extracted
 * from a {@code TutorSession}, {@code InteractionResult}, {@code ConversationContext}, and {@code
 * LessonContent} once, by {@code ReflectionContext#from}.
 */
@Component
public class FeedbackEngine {
    private final FeedbackManager feedbackManager;
    public FeedbackEngine(FeedbackManager feedbackManager) {
        this.feedbackManager = feedbackManager;
    }
    /**
     * Runs one feedback generation for {@code context}: asks {@link FeedbackManager} to reflect
     * on the session and generate feedback content. Returns the resulting {@link Outcome} -- the
     * caller ({@link FeedbackService}) is responsible for computing {@link FeedbackConfidence},
     * assembling the final {@link FeedbackResult} via {@link FeedbackFactory}, and persisting the
     * history row.
     */
    public Outcome generate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");
        FeedbackManager.FeedbackDecision decision = feedbackManager.process(context);
        return new Outcome(decision.profile(), decision.summary(), decision.generated());
    }
    /**
     * The triple of values one {@link #generate(ReflectionContext)} call produces: the {@link
     * ReflectionProfile} to base {@link FeedbackConfidence} on, the {@link ReflectionSummary} to
     * attach to {@link FeedbackResult}, and the {@link FeedbackGenerator.GeneratedFeedback}
     * content to assemble it from. Mirrors {@code StudentInteractionEngine.Outcome}'s exact shape
     * and reasoning from Chapter 10D.
     */
    public record Outcome(ReflectionProfile profile, ReflectionSummary summary,
                           FeedbackGenerator.GeneratedFeedback generated) {
        public Outcome {
            Objects.requireNonNull(profile, "profile");
            Objects.requireNonNull(summary, "summary");
            Objects.requireNonNull(generated, "generated");
        }
    }
}
