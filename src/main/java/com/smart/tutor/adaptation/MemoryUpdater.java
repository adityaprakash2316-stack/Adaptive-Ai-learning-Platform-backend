package com.smart.tutor.adaptation;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class MemoryUpdater {

    public MemorySummary update(AdaptationContext context, AdaptationProfile profile) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        return new MemorySummary(
                context.studentId(),
                context.tutorSessionId(),
                profile.state(),
                profile.overallSessionPerformance(),
                profile.strengths(),
                profile.improvementAreas(),
                context.conversationTurnCount(),
                context.lessonDeliveryCount());
    }

    public record MemorySummary(
            Long studentId,
            String tutorSessionId,
            AdaptationState state,
            double overallSessionPerformance,
            List<String> recentStrengths,
            List<String> recentImprovementAreas,
            int conversationTurnCount,
            int lessonDeliveryCount) {
    }
}
