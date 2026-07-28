package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class InteractionPreferenceAnalyzer {

    public Result analyze(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");

        double averageEngagement = context.interactions().stream()
                .mapToDouble(PersonalizationContext.InteractionSnapshot::engagementScore)
                .average().orElse(0.0);
        double averageParticipation = context.interactions().stream()
                .mapToDouble(PersonalizationContext.InteractionSnapshot::participationScore)
                .average().orElse(0.0);
        double averageConfidence = context.interactions().stream()
                .mapToDouble(PersonalizationContext.InteractionSnapshot::confidenceScore)
                .average().orElse(0.0);

        Map<String, Long> feedbackTypeCounts = new HashMap<>();
        for (PersonalizationContext.FeedbackSnapshot feedback : context.feedbackEntries()) {
            String type = feedback.feedbackType() == null ? "UNKNOWN" : feedback.feedbackType();
            feedbackTypeCounts.merge(type, 1L, Long::sum);
        }

        InteractionStyle interactionStyle = averageParticipation >= 0.6 ? InteractionStyle.CONVERSATIONAL
                : averageEngagement >= 0.6 ? InteractionStyle.PRACTICE_DRIVEN
                : InteractionStyle.QUESTION_DRIVEN;

        ExplanationStyle explanationStyle = averageConfidence >= 0.6 ? ExplanationStyle.CONCISE
                : ExplanationStyle.DETAILED;

        long quizInteractionCount = context.interactions().stream()
                .filter(i -> "QUIZ".equalsIgnoreCase(i.lessonType()))
                .count();
        AssessmentStyle assessmentStyle = !context.interactions().isEmpty()
                && quizInteractionCount >= context.interactions().size() / 2.0
                ? AssessmentStyle.QUIZ_BASED
                : AssessmentStyle.PROJECT_BASED;

        MotivationPattern motivationPattern = context.motivationScore() >= 0.6 ? MotivationPattern.INTRINSIC
                : context.persistenceScore() >= 0.6 ? MotivationPattern.GOAL_ORIENTED
                : MotivationPattern.NEEDS_ENCOURAGEMENT;

        double confidenceValue = context.interactions().isEmpty() ? 0.2
                : Math.min(1.0, 0.3 + (context.interactions().size() / 20.0));

        return new Result(interactionStyle, explanationStyle, assessmentStyle, motivationPattern,
                PersonalizationConfidence.of(confidenceValue), Map.copyOf(feedbackTypeCounts));
    }

    public enum InteractionStyle { CONVERSATIONAL, PRACTICE_DRIVEN, QUESTION_DRIVEN }

    public enum ExplanationStyle { CONCISE, DETAILED }

    public enum AssessmentStyle { QUIZ_BASED, PROJECT_BASED }

    public enum MotivationPattern { INTRINSIC, GOAL_ORIENTED, NEEDS_ENCOURAGEMENT }

    public record Result(InteractionStyle interactionStyle, ExplanationStyle explanationStyle,
                          AssessmentStyle assessmentStyle, MotivationPattern motivationPattern,
                          PersonalizationConfidence confidence, Map<String, Long> feedbackTypeDistribution) {
    }
}
