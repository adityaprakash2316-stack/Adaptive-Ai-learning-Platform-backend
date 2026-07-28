package com.smart.tutor.knowledgegap;

import java.util.List;
import java.util.Objects;

public record KnowledgeGapProfile(
        List<KnowledgeGap> missingConcepts,
        List<KnowledgeGap> weakConcepts,
        List<KnowledgeGap> prerequisiteGaps,
        List<KnowledgeGap> masteryGaps,
        List<KnowledgeGap> forgottenConcepts,
        List<KnowledgeGap> revisionNeeds,
        List<ConceptDependencyAnalyzer.Finding> dependencyFindings,
        KnowledgeGapScore overallSeverity,
        KnowledgeGapConfidence overallConfidence,
        List<KnowledgeGapReason> reasons) {

    public KnowledgeGapProfile {
        missingConcepts = missingConcepts == null ? List.of() : List.copyOf(missingConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        prerequisiteGaps = prerequisiteGaps == null ? List.of() : List.copyOf(prerequisiteGaps);
        masteryGaps = masteryGaps == null ? List.of() : List.copyOf(masteryGaps);
        forgottenConcepts = forgottenConcepts == null ? List.of() : List.copyOf(forgottenConcepts);
        revisionNeeds = revisionNeeds == null ? List.of() : List.copyOf(revisionNeeds);
        dependencyFindings = dependencyFindings == null ? List.of() : List.copyOf(dependencyFindings);
        Objects.requireNonNull(overallSeverity, "overallSeverity");
        Objects.requireNonNull(overallConfidence, "overallConfidence");
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
