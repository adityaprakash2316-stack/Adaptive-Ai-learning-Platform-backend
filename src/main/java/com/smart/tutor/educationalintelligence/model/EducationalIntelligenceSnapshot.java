package com.smart.tutor.educationalintelligence.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * A point-in-time snapshot of a previously built {@link EducationalIntelligenceProfile}, as read
 * back from history storage. Intentionally smaller than the full profile -- it carries the
 * identifying ids of every upstream engine's contribution plus the derived score/readiness, which
 * is enough to chart a student's educational trajectory over time without re-fetching (and
 * re-coupling to) every upstream engine's full report shape.
 */
public record EducationalIntelligenceSnapshot(
        String profileId,
        Long studentId,
        double educationalScoreValue,
        EducationalScore.Band educationalScoreBand,
        LearningReadiness learningReadiness,
        String analyticsId,
        String personalizationId,
        String knowledgeGapId,
        String recommendationId,
        String difficultyId,
        String learningPathId,
        String reflectionId,
        double confidenceCompletenessRatio,
        String headline,
        List<String> highlights,
        LocalDateTime generatedAt) {

    public EducationalIntelligenceSnapshot {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(educationalScoreBand, "educationalScoreBand");
        Objects.requireNonNull(learningReadiness, "learningReadiness");
        Objects.requireNonNull(generatedAt, "generatedAt");
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
