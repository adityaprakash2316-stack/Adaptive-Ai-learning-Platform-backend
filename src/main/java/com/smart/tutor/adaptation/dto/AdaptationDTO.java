package com.smart.tutor.adaptation.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record AdaptationDTO(
        String adaptationId,
        Long studentId,
        String tutorSessionId,
        String adaptationState,
        double overallSessionPerformance,
        double motivationScoreAfter,
        double persistenceScoreAfter,
        List<String> conceptsReinforced,
        List<String> conceptsFlaggedWeak,
        int conversationTurnCount,
        int lessonDeliveryCount,
        Long behaviorId,
        Long featureStoreId,
        List<String> featuresUpdated,
        String adaptationHeadline,
        List<String> adaptationHighlights,
        LocalDateTime timestamp) {

    public AdaptationDTO {
        Objects.requireNonNull(adaptationId, "adaptationId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(adaptationState, "adaptationState");
        Objects.requireNonNull(adaptationHeadline, "adaptationHeadline");
        Objects.requireNonNull(timestamp, "timestamp");
        conceptsReinforced = conceptsReinforced == null ? List.of() : List.copyOf(conceptsReinforced);
        conceptsFlaggedWeak = conceptsFlaggedWeak == null ? List.of() : List.copyOf(conceptsFlaggedWeak);
        featuresUpdated = featuresUpdated == null ? List.of() : List.copyOf(featuresUpdated);
        adaptationHighlights = adaptationHighlights == null ? List.of() : List.copyOf(adaptationHighlights);
    }
}
