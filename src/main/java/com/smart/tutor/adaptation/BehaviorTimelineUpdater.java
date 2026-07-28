package com.smart.tutor.adaptation;

import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.StudentBehaviorRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class BehaviorTimelineUpdater {

    private static final String SOURCE = "ADAPTATION";

    private final StudentBehaviorRepository repository;

    public BehaviorTimelineUpdater(StudentBehaviorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TimelineEntry update(AdaptationContext context, AdaptationProfile profile) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        StudentBehavior behavior = new StudentBehavior();
        behavior.setStudentId(context.studentId());
        behavior.setSessionId(context.sessionId());
        behavior.setTimestamp(LocalDateTime.now());
        behavior.setSource(SOURCE);
        behavior.setMasteryScore(profile.overallSessionPerformance());
        behavior.setConfidenceScore(profile.confidenceValue());
        behavior.setBehaviorPrediction(profile.state().name());
        behavior.setTimeSpentSeconds((int) Math.min(Integer.MAX_VALUE, context.sessionDurationMinutes() * 60));

        StudentBehavior saved = repository.save(behavior);

        return new TimelineEntry(
                saved.getId(),
                context.studentId(),
                context.tutorSessionId(),
                profile.state(),
                profile.overallSessionPerformance(),
                saved.getTimestamp());
    }

    public record TimelineEntry(
            Long behaviorId,
            Long studentId,
            String tutorSessionId,
            AdaptationState state,
            double overallSessionPerformance,
            LocalDateTime recordedAt) {
    }
}
