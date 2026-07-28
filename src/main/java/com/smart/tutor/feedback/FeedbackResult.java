package com.smart.tutor.feedback;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Feedback Result (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Return ONLY FeedbackResult" (chapter brief's IMPORTANT section) -- the one and only value
 * {@link FeedbackEngine} produces, mirroring how {@code InteractionResult} was Chapter 10D's own
 * single-output discipline, {@code LessonContent} was Chapter 10C's, and {@code
 * ConversationResponse} was Chapter 10B's. Carries every field the brief's OUTPUT section names,
 * in the order listed there: {@link #feedbackId()} (Feedback ID), {@link #feedbackMessage()}
 * (Feedback Message), {@link #feedbackType()} (Feedback Type), {@link #reflectionSummary()}
 * (Reflection Summary), {@link #motivationMessage()} (Motivation Message), {@link #strengths()}
 * (Strengths), {@link #improvementAreas()} (Improvement Areas), {@link #nextRecommendation()}
 * (Next Recommendation), {@link #sessionSummary()} (Session Summary), {@link
 * #feedbackConfidence()} (Feedback Confidence), {@link #timestamp()} (Timestamp), {@link
 * #studentId()} (Student ID), and {@link #sessionId()} (Session ID).
 *
 * <p>Deliberately carries no strategy, memory, or profile-update field anywhere -- the brief's
 * IMPORTANT section is explicit that this chapter must never permanently update the student
 * profile, retrain models, modify memory, or change tutoring strategy. Everything here describes
 * only the feedback generated for <em>this</em> tutoring session so far.
 *
 * <p><b>Forward dependency:</b> the chapter brief's DOCUMENTATION section asks this chapter to
 * "explain how Chapter 10F (Continuous Adaptation Engine) will consume {@code FeedbackResult}" --
 * see this project's Chapter 10E architecture notes. In short: Chapter 10F is expected to read
 * {@link #strengths()}, {@link #improvementAreas()}, and {@link #nextRecommendation()} as
 * read-only signals about how one session went, the same one-directional, read-only relationship
 * {@link #from} types themselves have with this chapter -- Chapter 10F would be responsible for
 * translating "what happened" into any actual adaptation, never this chapter.
 */
public record FeedbackResult(
        String feedbackId,
        String feedbackMessage,
        FeedbackType feedbackType,
        ReflectionSummary reflectionSummary,
        String motivationMessage,
        List<String> strengths,
        List<String> improvementAreas,
        FeedbackRecommendation nextRecommendation,
        String sessionSummary,
        FeedbackConfidence feedbackConfidence,
        LocalDateTime timestamp,
        Long studentId,
        Long sessionId) {

    public FeedbackResult {
        Objects.requireNonNull(feedbackId, "feedbackId");
        Objects.requireNonNull(feedbackMessage, "feedbackMessage");
        Objects.requireNonNull(feedbackType, "feedbackType");
        Objects.requireNonNull(reflectionSummary, "reflectionSummary");
        Objects.requireNonNull(motivationMessage, "motivationMessage");
        Objects.requireNonNull(nextRecommendation, "nextRecommendation");
        Objects.requireNonNull(sessionSummary, "sessionSummary");
        Objects.requireNonNull(feedbackConfidence, "feedbackConfidence");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(studentId, "studentId");
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        improvementAreas = improvementAreas == null ? List.of() : List.copyOf(improvementAreas);
    }

    /** Stamps {@link #timestamp()} at construction time -- the single call site {@link
     * FeedbackFactory} uses to assemble the final result every feedback generation produces. */
    public static FeedbackResult of(String feedbackId, String feedbackMessage, FeedbackType feedbackType,
                                     ReflectionSummary reflectionSummary, String motivationMessage,
                                     List<String> strengths, List<String> improvementAreas,
                                     FeedbackRecommendation nextRecommendation, String sessionSummary,
                                     FeedbackConfidence feedbackConfidence, Long studentId, Long sessionId) {
        return new FeedbackResult(feedbackId, feedbackMessage, feedbackType, reflectionSummary, motivationMessage,
                strengths, improvementAreas, nextRecommendation, sessionSummary, feedbackConfidence,
                LocalDateTime.now(), studentId, sessionId);
    }

    /**
     * The eleven feedback kinds named verbatim in the chapter brief's GENERATE FEEDBACK section.
     * Nested here rather than as a top-level file, mirroring {@code LessonContent.LessonType}'s
     * own nested-enum convention in Chapter 10C for an enum that only ever appears as one
     * record's field type. {@link FeedbackGenerator} is the only class that decides which of
     * these applies to a given generation -- the single <em>primary</em> type this feedback pass
     * is centered on, even though a generated message may also touch on several of the others
     * (e.g. an {@link #INCORRECT_ANSWER_FEEDBACK} pass still carries an {@link #ENCOURAGEMENT}
     * line in {@link #motivationMessage()}).
     */
    public enum FeedbackType {
        CORRECT_ANSWER_FEEDBACK,
        INCORRECT_ANSWER_FEEDBACK,
        PARTIAL_UNDERSTANDING_FEEDBACK,
        CONFIDENCE_FEEDBACK,
        ENCOURAGEMENT,
        MOTIVATION,
        LEARNING_TIP,
        REVISION_SUGGESTION,
        SESSION_SUMMARY,
        ACHIEVEMENT_RECOGNITION,
        NEXT_STEP_RECOMMENDATION
    }
}
