package com.smart.tutor.educationalintelligence.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Provenance metadata describing which upstream engines contributed to an {@link
 * EducationalIntelligenceProfile}, which report/profile id each one produced, and how complete
 * (confidence-wise) the resulting picture is. This is what lets a downstream consumer -- in
 * particular the Python ML backend -- trace every field in the profile back to the engine that
 * produced it, without the integration engine re-deriving or re-interpreting any of that data.
 */
public record EducationalIntelligenceMetadata(
        List<String> dataSourcesUsed,
        Map<String, String> sourceProfileIds,
        double confidenceCompletenessRatio,
        LocalDateTime computedAt) {

    public EducationalIntelligenceMetadata {
        Objects.requireNonNull(computedAt, "computedAt");
        dataSourcesUsed = dataSourcesUsed == null ? List.of() : List.copyOf(dataSourcesUsed);
        sourceProfileIds = sourceProfileIds == null ? Map.of() : Map.copyOf(sourceProfileIds);
        confidenceCompletenessRatio = Math.max(0.0, Math.min(1.0, confidenceCompletenessRatio));
    }

    public static EducationalIntelligenceMetadata of(List<String> dataSourcesUsed,
                                                       Map<String, String> sourceProfileIds,
                                                       double confidenceCompletenessRatio) {
        return new EducationalIntelligenceMetadata(dataSourcesUsed, sourceProfileIds,
                confidenceCompletenessRatio, LocalDateTime.now());
    }
}
