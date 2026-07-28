package com.smart.tutor.knowledgegap.dto;

import com.smart.tutor.knowledgegap.ConceptDependencyAnalyzer;
import com.smart.tutor.knowledgegap.KnowledgeGap;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record KnowledgeGapDTO(
        String gapId,
        Long studentId,
        List<KnowledgeGap> missingConcepts,
        List<KnowledgeGap> weakConcepts,
        List<KnowledgeGap> prerequisiteGaps,
        List<KnowledgeGap> masteryGaps,
        List<KnowledgeGap> forgottenConcepts,
        List<KnowledgeGap> revisionNeeds,
        List<ConceptDependencyAnalyzer.Finding> dependencyAnalysis,
        double severityValue,
        KnowledgeGapScore.Band severityBand,
        double confidenceValue,
        KnowledgeGapConfidence.Band confidenceBand,
        List<String> recommendedRevisionAreas,
        String headline,
        List<String> highlights,
        LocalDateTime timestamp) {

    public KnowledgeGapDTO {
        Objects.requireNonNull(gapId, "gapId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(severityBand, "severityBand");
        Objects.requireNonNull(confidenceBand, "confidenceBand");
        Objects.requireNonNull(headline, "headline");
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
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
