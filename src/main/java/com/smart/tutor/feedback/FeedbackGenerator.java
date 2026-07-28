package com.smart.tutor.feedback;

import com.smart.tutor.interaction.InteractionEvaluation;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Feedback Generator (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Creates personalized feedback" (chapter brief's RESPONSIBILITIES section). The only class
 * in this package that turns a {@link ReflectionContext}/{@link ReflectionProfile} pair into
 * worded feedback content -- every category named in the brief's GENERATE FEEDBACK section:
 * correct/incorrect/partial-understanding feedback, confidence feedback, encouragement,
 * motivation, learning tips, revision suggestions, a session summary, achievement recognition,
 * and a next-step recommendation. A pure, deterministic, stateless function of the {@link
 * ReflectionProfile} {@link ReflectionAnalyzer} already produced -- it never re-scores anything
 * itself, exactly the same division of labor {@code LessonRenderer} keeps from {@code
 * LessonManager} in Chapter 10C.
 *
 * <p><b>Design assumption flagged for verification:</b> message wording below is this
 * generator's own documented default template set, pending real tutoring-copy review -- the same
 * "flagged for verification" posture {@code InteractionAnalyzer}'s scoring thresholds and {@code
 * LessonManager}'s fallback lesson type both took in their own chapters.
 */
@Component
public class FeedbackGenerator {

    /**
     * Builds every piece of worded feedback content for one {@link ReflectionContext}/{@link
     * ReflectionProfile} pair. {@link FeedbackManager} is expected to call this exactly once per
     * feedback generation, after {@link ReflectionAnalyzer#analyze(ReflectionContext)}.
     */
    public GeneratedFeedback generate(ReflectionContext context, ReflectionProfile profile) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        FeedbackResult.FeedbackType type = determineType(context, profile);
        String feedbackMessage = buildFeedbackMessage(context, profile, type);
        String motivationMessage = buildMotivationMessage(profile);
        FeedbackRecommendation recommendation = buildRecommendation(context, profile);
        String sessionSummary = buildSessionSummary(context, profile);

        return new GeneratedFeedback(type, feedbackMessage, motivationMessage, recommendation, sessionSummary);
    }

    private FeedbackResult.FeedbackType determineType(ReflectionContext context, ReflectionProfile profile) {
        if (context.totalSteps() > 0 && context.currentExecutionStep() >= context.totalSteps()) {
            return FeedbackResult.FeedbackType.SESSION_SUMMARY;
        }
        if (profile.state() == ReflectionState.EXCELLING) {
            return FeedbackResult.FeedbackType.ACHIEVEMENT_RECOGNITION;
        }
        return switch (context.correctness()) {
            case CORRECT -> FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK;
            case INCORRECT -> FeedbackResult.FeedbackType.INCORRECT_ANSWER_FEEDBACK;
            case PARTIAL -> FeedbackResult.FeedbackType.PARTIAL_UNDERSTANDING_FEEDBACK;
            case SKIPPED -> FeedbackResult.FeedbackType.CONFIDENCE_FEEDBACK;
        };
    }

    private String buildFeedbackMessage(ReflectionContext context, ReflectionProfile profile,
                                         FeedbackResult.FeedbackType type) {
        String base = switch (context.correctness()) {
            case CORRECT -> "Correct! Your response showed solid understanding.";
            case INCORRECT -> "That wasn't quite right, but reviewing it now will help it stick.";
            case PARTIAL -> "You're on the right track -- some parts of your response show good "
                    + "understanding, while others could use more clarity.";
            case SKIPPED -> "No response was recorded for this step -- that's okay, let's keep moving.";
        };
        if (!profile.improvementAreas().isEmpty()) {
            base = base + " " + profile.improvementAreas().get(0) + ".";
        }
        return base;
    }

    private String buildMotivationMessage(ReflectionProfile profile) {
        return switch (profile.state()) {
            case STRUGGLING -> "This part is tough, but every attempt is helping you build "
                    + "understanding. Keep going.";
            case DEVELOPING -> "You're making progress -- stick with it and it will keep getting easier.";
            case PROGRESSING -> "Good steady work. You're building real understanding here.";
            case PROFICIENT -> "You're handling this well. A little more practice and you'll have "
                    + "it mastered.";
            case EXCELLING -> "Excellent work -- you're clearly mastering this material.";
        };
    }

    private FeedbackRecommendation buildRecommendation(ReflectionContext context, ReflectionProfile profile) {
        if (context.correctness() == InteractionEvaluation.CorrectnessLevel.INCORRECT) {
            return FeedbackRecommendation.of(
                    "Review one worked example before attempting the next challenge.",
                    "An incorrect response usually means the underlying concept needs one more pass "
                            + "before moving on.",
                    FeedbackRecommendation.Priority.HIGH);
        }
        if (context.correctness() == InteractionEvaluation.CorrectnessLevel.PARTIAL) {
            return FeedbackRecommendation.of(
                    "Review one worked example before attempting the next challenge.",
                    "A partially-understood response benefits from seeing the reasoning laid out "
                            + "once more.",
                    FeedbackRecommendation.Priority.MEDIUM);
        }
        if (profile.state() == ReflectionState.EXCELLING) {
            return FeedbackRecommendation.of(
                    "Move on to the next challenge -- you're ready for it.",
                    "Every reflected signal this session is strong.",
                    FeedbackRecommendation.Priority.LOW);
        }
        return FeedbackRecommendation.of(
                "Continue to the next step at your own pace.",
                "This session's signals are steady with no specific concern to address first.",
                FeedbackRecommendation.Priority.LOW);
    }

    private String buildSessionSummary(ReflectionContext context, ReflectionProfile profile) {
        int completed = context.currentExecutionStep();
        int total = context.totalSteps();
        String engagementWord = switch (profile.engagement().band()) {
            case HIGH -> "excellent";
            case MEDIUM -> "good";
            case LOW -> "limited";
        };
        return "Completed " + completed + " of " + total + " planned activities with " + engagementWord
                + " engagement.";
    }

    /**
     * The bundle of generated content one {@link #generate(ReflectionContext, ReflectionProfile)}
     * call produces: the {@link FeedbackResult.FeedbackType}, the feedback message, the
     * motivation message, the {@link FeedbackRecommendation}, and the session summary text.
     * {@link FeedbackManager} bundles this together with the {@link ReflectionProfile} and {@link
     * ReflectionSummary} into a {@code FeedbackDecision} for {@link FeedbackEngine}.
     */
    public record GeneratedFeedback(FeedbackResult.FeedbackType type, String feedbackMessage,
                                     String motivationMessage, FeedbackRecommendation recommendation,
                                     String sessionSummary) {

        public GeneratedFeedback {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(feedbackMessage, "feedbackMessage");
            Objects.requireNonNull(motivationMessage, "motivationMessage");
            Objects.requireNonNull(recommendation, "recommendation");
            Objects.requireNonNull(sessionSummary, "sessionSummary");
        }
    }
}
