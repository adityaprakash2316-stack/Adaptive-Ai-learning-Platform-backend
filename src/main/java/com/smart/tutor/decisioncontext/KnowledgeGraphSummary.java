package com.smart.tutor.decisioncontext;

import com.smart.tutor.model.Concept;

import java.util.List;

/**
 * Knowledge Graph Summary (Chapter 9A).
 *
 * The Decision Context's read of {@code KnowledgeGraphService} for the
 * student's current concept -- deliberately just the three questions
 * Chapter 9B will actually need answered ("is there a weak prerequisite
 * to redirect to?", "what would the recommended study path be?", "what
 * unlocks once this concept is mastered?"), not a full graph traversal
 * API. DecisionContextBuilder computes this once per context; nothing
 * about it is a decision -- it is data KnowledgeGraphService already
 * knows how to compute, carried alongside everything else.
 */
public record KnowledgeGraphSummary(
        Long currentConceptId,
        String currentConceptName,
        boolean prerequisitesSatisfied,
        Concept weakestUpstreamConcept,
        List<Concept> recommendedStudyPath,
        List<Concept> unlockedOnMastery
) {
    public static KnowledgeGraphSummary empty(Long conceptId) {
        return new KnowledgeGraphSummary(conceptId, null, true, null, List.of(), List.of());
    }
}
