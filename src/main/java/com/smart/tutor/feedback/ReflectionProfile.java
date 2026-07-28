package com.smart.tutor.feedback;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionScore;
import java.util.List;
import java.util.Objects;
/**
 * Reflection Profile (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>The complete output of one {@link ReflectionAnalyzer#analyze(ReflectionContext)} call --
 * every signal named in the chapter brief's REFLECTION SHOULD ANALYZE section, bundled into one
 * value: {@link #interactionScore()}, {@link #accuracy()}, {@link #confidence()}, {@link
 * #participation()}, {@link #engagement()}, {@link #responsesRecorded()} (Response Time /
 * Attempt Count proxy, see {@link ReflectionContext}'s own docs), {@link
 * #lessonProgressFraction()} (Lesson Progress), and the single rolled-up {@link
 * #currentSessionPerformance()} (Current Session Performance). Mirrors {@code
 * InteractionEvaluation}'s exact bundling role from Chapter 10D, one layer up.
 *
 * <p>{@link #strengths()} and {@link #improvementAreas()} are {@link ReflectionAnalyzer}'s own
 * plain-language findings -- e.g. "Strong participation", "Explain base cases more clearly" --
 * carried here so {@link FeedbackGenerator} has ready-made, already-worded lists to hand straight
 * onto {@link FeedbackResult} rather than re-deriving them from the raw scores itself, the same
 * "ready-made description" role {@code InteractionSummary} played for a future Chapter 10E in its
 * own Chapter 10D docs.
 *
 * <p>Deliberately carries no strategy, memory, or profile-update field anywhere -- the brief's
 * IMPORTANT section is explicit that this chapter must never update {@code
 * StudentLearningProfile}, modify Memory, or change tutoring strategy. This is a
 * this-session-only reflection, discarded by every caller above {@link FeedbackService} except as
 * a durable {@code FeedbackHistory} row.
 */
public record ReflectionProfile(
        InteractionScore interactionScore,
        InteractionScore accuracy,
        InteractionConfidence confidence,
        InteractionScore participation,
        InteractionScore engagement,
        int responsesRecorded,
        double lessonProgressFraction,
        double currentSessionPerformance,
        ReflectionState state,
        List<String> strengths,
        List<String> improvementAreas) {
    public ReflectionProfile {
        Objects.requireNonNull(interactionScore, "interactionScore");
        Objects.requireNonNull(accuracy, "accuracy");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(participation, "participation");
        Objects.requireNonNull(engagement, "engagement");
        Objects.requireNonNull(state, "state");
        if (responsesRecorded < 0) {
            throw new IllegalArgumentException("responsesRecorded must be >= 0, got " + responsesRecorded);
        }
        if (currentSessionPerformance < 0.0 || currentSessionPerformance > 1.0) {
            throw new IllegalArgumentException(
                    "currentSessionPerformance must be within [0.0, 1.0], got " + currentSessionPerformance);
        }
        lessonProgressFraction = Math.max(0.0, Math.min(1.0, lessonProgressFraction));
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        improvementAreas = improvementAreas == null ? List.of() : List.copyOf(improvementAreas);
    }
}
