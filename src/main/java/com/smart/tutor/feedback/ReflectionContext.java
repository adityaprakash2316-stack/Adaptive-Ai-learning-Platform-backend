package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.conversation.ConversationContext;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionResult;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent;

import java.util.Objects;

/**
 * Reflection Context (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Receive ONLY TutorSession, InteractionResult, ConversationContext, LessonContent,
 * ExecutionStep" (chapter brief's INPUT section) -- the extraction boundary off exactly those
 * five types, mirroring the role {@code ConversationContext} itself played in front of {@code
 * TutorSession} in Chapter 10B and {@code InteractionContext} played in front of {@code
 * TutorSession}/{@code LessonContent}/{@code ConversationResponse} in Chapter 10D. {@link
 * #from(TutorSession, InteractionResult, ConversationContext, LessonContent)} copies out exactly
 * the structural fields one feedback generation needs -- never a live reference back to any
 * source object -- keeping the brief's "Never directly call Prediction Engine / Reasoning Engine
 * / Learning Diagnosis / Strategy Selection / Execution Planning / Memory / Knowledge Graph"
 * boundary a mechanical guarantee rather than a convention {@link ReflectionAnalyzer} has to
 * remember to honor on every call.
 *
 * <p>Note on {@code ExecutionStep}: exactly like {@code ConversationContext} in Chapter 10B, this
 * class never imports {@code com.smart.tutor.execution.ExecutionStep} directly. {@link
 * #currentStepSnapshot()} is {@link TutorContext.StepSnapshot} -- the same structural,
 * content-free echo of whichever step the session is on that {@code ConversationContext} itself
 * already reuses -- read off {@code session.context()} at {@code session.state()}'s current
 * index, never a live {@code ExecutionStep} reference. {@link #totalSteps()} similarly comes from
 * {@code TutorContext#totalSteps()}, not from re-querying Execution Planning.
 *
 * <p>Response time and attempt count -- named in the brief's REFLECTION SHOULD ANALYZE section --
 * are deliberately absent as raw fields here: neither {@link InteractionResult} nor any of the
 * other four allowed input types carries a raw {@code responseTimeMillis} or {@code
 * attemptNumber} value forward from Chapter 10D (see {@code InteractionResult}'s own field list).
 * Re-deriving them would mean reaching past {@link InteractionResult} into {@code
 * InteractionContext}, which this chapter's INPUT boundary does not allow. Instead {@link
 * #responsesRecorded()} -- {@code session.responses().size()}, always available on {@link
 * TutorSession} -- stands in as this chapter's own documented proxy for participation/attempt
 * volume, and {@link InteractionResult#engagement()} (already timing-derived by {@code
 * InteractionAnalyzer} in Chapter 10D) stands in for a raw response-time signal. Flagged for
 * verification against a richer upstream signal once one is exposed, the same graceful-default
 * posture {@code InteractionAnalyzer}'s own timing thresholds took in Chapter 10D.
 */
public record ReflectionContext(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        String interactionId,
        InteractionScore interactionScore,
        InteractionScore accuracy,
        InteractionConfidence confidence,
        InteractionScore engagement,
        InteractionScore participation,
        InteractionScore completionScore,
        InteractionEvaluation.CorrectnessLevel correctness,
        InteractionSummary interactionSummary,
        int currentExecutionStep,
        int totalSteps,
        LessonContent.LessonType currentLesson,
        String lessonId,
        TutorContext.StepSnapshot currentStepSnapshot,
        TutorStatus tutorStatus,
        boolean checkpoint,
        boolean blockingCheckpoint,
        int responsesRecorded) {

    public ReflectionContext {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(interactionId, "interactionId");
        Objects.requireNonNull(interactionScore, "interactionScore");
        Objects.requireNonNull(accuracy, "accuracy");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(engagement, "engagement");
        Objects.requireNonNull(participation, "participation");
        Objects.requireNonNull(completionScore, "completionScore");
        Objects.requireNonNull(correctness, "correctness");
        Objects.requireNonNull(interactionSummary, "interactionSummary");
        Objects.requireNonNull(tutorStatus, "tutorStatus");
        if (currentExecutionStep < 0) {
            throw new IllegalArgumentException("currentExecutionStep must be >= 0, got " + currentExecutionStep);
        }
        if (totalSteps < 0) {
            throw new IllegalArgumentException("totalSteps must be >= 0, got " + totalSteps);
        }
        if (responsesRecorded < 0) {
            throw new IllegalArgumentException("responsesRecorded must be >= 0, got " + responsesRecorded);
        }
    }

    /**
     * Copies every field one feedback generation needs out of {@code session}, {@code
     * interactionResult}, {@code conversationContext}, and {@code lessonContent}. {@link
     * #currentStepSnapshot()}, {@link #checkpoint()}, and {@link #blockingCheckpoint()} are taken
     * directly off {@code conversationContext} rather than re-derived from {@code session} --
     * this chapter trusts the same already-computed values {@code ConversationContext#from}
     * itself derived in Chapter 10B, so this chapter's view of "where is this session right now"
     * can never drift from Chapter 10B's own.
     */
    public static ReflectionContext from(TutorSession session, InteractionResult interactionResult,
                                          ConversationContext conversationContext, LessonContent lessonContent) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(interactionResult, "interactionResult");
        Objects.requireNonNull(conversationContext, "conversationContext");
        Objects.requireNonNull(lessonContent, "lessonContent");

        return new ReflectionContext(
                session.tutorSessionId(),
                interactionResult.studentId(),
                interactionResult.sessionId(),
                interactionResult.interactionId(),
                interactionResult.interactionScore(),
                interactionResult.accuracy(),
                interactionResult.confidence(),
                interactionResult.engagement(),
                interactionResult.participation(),
                interactionResult.completionScore(),
                interactionResult.correctness(),
                interactionResult.summary(),
                interactionResult.currentStep(),
                session.context().totalSteps(),
                interactionResult.currentLesson(),
                lessonContent.lessonId(),
                conversationContext.currentStep(),
                conversationContext.tutorStatus(),
                conversationContext.checkpoint(),
                conversationContext.blockingCheckpoint(),
                session.responses().size());
    }

    /** Fraction of {@link #totalSteps()} completed so far, clamped to {@code [0.0, 1.0]}; {@code
     * 0.0} when {@link #totalSteps()} is zero rather than dividing by zero. */
    public double lessonProgressFraction() {
        if (totalSteps == 0) {
            return 0.0;
        }
        double fraction = currentExecutionStep / (double) totalSteps;
        return Math.max(0.0, Math.min(1.0, fraction));
    }
}
