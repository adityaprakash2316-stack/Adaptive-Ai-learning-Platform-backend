package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.feedback.FeedbackResult;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionResult;
import com.smart.tutor.interaction.InteractionScore;

import java.util.List;
import java.util.Objects;

/**
 * Adaptation Context (Chapter 10F -- Continuous Adaptation Engine).
 *
 * <p>Everything {@link AdaptationAnalyzer} and the five updaters ({@code LearningProfileUpdater},
 * {@code MemoryUpdater}, {@code KnowledgeGraphUpdater}, {@code BehaviorTimelineUpdater}, {@code
 * FeatureStoreUpdater}) need to apply a long-term adaptation for one tutor session interaction --
 * the reflected signals from {@code InteractionResult} and {@code FeedbackResult}, flattened onto
 * a single immutable record the same way {@code InteractionContext} and {@code PlanningContext}
 * flatten their own upstream sources elsewhere in this codebase.
 */
public record AdaptationContext(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        String interactionId,
        InteractionScore accuracy,
        InteractionScore engagement,
        InteractionConfidence confidence,
        InteractionEvaluation.CorrectnessLevel correctness,
        String feedbackId,
        FeedbackConfidence feedbackConfidence,
        List<String> feedbackStrengths,
        List<String> feedbackImprovementAreas,
        Integer totalSteps,
        Integer completedSteps,
        Double completionFraction,
        Integer conversationTurnCount,
        Integer lessonDeliveryCount,
        Integer responsesRecorded,
        TutorStatus tutorStatus,
        Long sessionDurationMinutes) {

    public AdaptationContext {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(interactionId, "interactionId");
        Objects.requireNonNull(accuracy, "accuracy");
        Objects.requireNonNull(engagement, "engagement");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(correctness, "correctness");
        Objects.requireNonNull(feedbackId, "feedbackId");
        Objects.requireNonNull(feedbackConfidence, "feedbackConfidence");
        Objects.requireNonNull(totalSteps, "totalSteps");
        Objects.requireNonNull(completedSteps, "completedSteps");
        Objects.requireNonNull(completionFraction, "completionFraction");
        Objects.requireNonNull(conversationTurnCount, "conversationTurnCount");
        Objects.requireNonNull(lessonDeliveryCount, "lessonDeliveryCount");
        Objects.requireNonNull(responsesRecorded, "responsesRecorded");
        Objects.requireNonNull(tutorStatus, "tutorStatus");
        Objects.requireNonNull(sessionDurationMinutes, "sessionDurationMinutes");

        if (totalSteps < 0) {
            throw new IllegalArgumentException("totalSteps must be >= 0, got " + totalSteps);
        }
        if (completedSteps < 0) {
            throw new IllegalArgumentException("completedSteps must be >= 0, got " + completedSteps);
        }
        if (conversationTurnCount < 0) {
            throw new IllegalArgumentException("conversationTurnCount must be >= 0, got " + conversationTurnCount);
        }
        if (lessonDeliveryCount < 0) {
            throw new IllegalArgumentException("lessonDeliveryCount must be >= 0, got " + lessonDeliveryCount);
        }
        if (responsesRecorded < 0) {
            throw new IllegalArgumentException("responsesRecorded must be >= 0, got " + responsesRecorded);
        }
        if (sessionDurationMinutes < 0) {
            throw new IllegalArgumentException("sessionDurationMinutes must be >= 0, got " + sessionDurationMinutes);
        }

        completionFraction = Math.max(0.0, Math.min(1.0, completionFraction));
        feedbackStrengths = feedbackStrengths == null ? List.of() : List.copyOf(feedbackStrengths);
        feedbackImprovementAreas = feedbackImprovementAreas == null ? List.of() : List.copyOf(feedbackImprovementAreas);
    }

    /**
     * Assembles an {@link AdaptationContext} from the upstream Chapter 10D/10E/9F outputs plus
     * the conversation turns and lesson deliveries observed so far this session -- the single
     * call site expected to replace ad hoc field-by-field construction once a future {@code
     * AdaptationController} caller wires the Continuous Adaptation Engine directly onto a live
     * {@code TutorSession}.
     */
    public static AdaptationContext from(TutorSession session, InteractionResult interactionResult,
                                          FeedbackResult feedbackResult, ExecutionPlan plan,
                                          List<?> conversationTurns, List<?> lessonDeliveries) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(interactionResult, "interactionResult");
        Objects.requireNonNull(feedbackResult, "feedbackResult");
        Objects.requireNonNull(plan, "plan");

        return new AdaptationContext(
                session.tutorSessionId(),
                session.studentId(),
                session.sessionId(),
                interactionResult.interactionId(),
                interactionResult.accuracy(),
                interactionResult.engagement(),
                interactionResult.confidence(),
                interactionResult.correctness(),
                feedbackResult.feedbackId(),
                feedbackResult.feedbackConfidence(),
                feedbackResult.strengths(),
                feedbackResult.improvementAreas(),
                plan.steps().size(),
                session.state().currentStepIndex(),
                session.state().completionPercentage() / 100.0,
                conversationTurns == null ? 0 : conversationTurns.size(),
                lessonDeliveries == null ? 0 : lessonDeliveries.size(),
                session.responses().size(),
                session.state().status(),
                (long) plan.estimatedSessionDurationMinutes());
    }
}
