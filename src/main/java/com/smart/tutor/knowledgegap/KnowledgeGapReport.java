package com.smart.tutor.knowledgegap;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record KnowledgeGapReport(
        String gapId,
        Long studentId,
        List<KnowledgeGap> missingConcepts,
        List<KnowledgeGap> weakConcepts,
        List<KnowledgeGap> prerequisiteGaps,
        List<KnowledgeGap> masteryGaps,
        List<KnowledgeGap> forgottenConcepts,
        List<KnowledgeGap> revisionNeeds,
        List<ConceptDependencyAnalyzer.Finding> dependencyAnalysis,
        KnowledgeGapScore severity,
        KnowledgeGapConfidence confidence,
        List<String> recommendedRevisionAreas,
        KnowledgeGapSummary summary,
        LocalDateTime timestamp) {

    public KnowledgeGapReport {
        Objects.requireNonNull(gapId, "gapId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(summary, "summary");
        Objects.requireNonNull(timestamp, "timestamp");
        missingConcepts = missingConcepts == null ? List.of() : List.copyOf(missingConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        prerequisiteGaps = prerequisiteGaps == null ? List.of() : List.copyOf(prerequisiteGaps);
        masteryGaps = masteryGaps == null ? List.of() : List.copyOf(masteryGaps);
        forgottenConcepts = forgottenConcepts == null ? List.of() : List.copyOf(forgottenConcepts);
        revisionNeeds = revisionNeeds == null ? List.of() : List.copyOf(revisionNeeds);
        dependencyAnalysis = dependencyAnalysis == null ? List.of() : List.copyOf(dependencyAnalysis);
        recommendedRevisionAreas = recommendedRevisionAreas == null
                ? List.of() : List.copyOf(recommendedRevisionAreas);
    }

    public static KnowledgeGapReport of(String gapId, Long studentId, List<KnowledgeGap> missingConcepts,
                                         List<KnowledgeGap> weakConcepts, List<KnowledgeGap> prerequisiteGaps,
                                         List<KnowledgeGap> masteryGaps, List<KnowledgeGap> forgottenConcepts,
                                         List<KnowledgeGap> revisionNeeds,
                                         List<ConceptDependencyAnalyzer.Finding> dependencyAnalysis,
                                         KnowledgeGapScore severity, KnowledgeGapConfidence confidence,
                                         List<String> recommendedRevisionAreas, KnowledgeGapSummary summary) {
        return new KnowledgeGapReport(gapId, studentId, missingConcepts, weakConcepts, prerequisiteGaps,
                masteryGaps, forgottenConcepts, revisionNeeds, dependencyAnalysis, severity, confidence,
                recommendedRevisionAreas, summary, LocalDateTime.now());
    }
}
