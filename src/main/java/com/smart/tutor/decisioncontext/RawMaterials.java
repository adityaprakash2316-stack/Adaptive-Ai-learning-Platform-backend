package com.smart.tutor.decisioncontext;

import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.dto.memory.MemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.prediction.PredictionResponse;

import java.util.List;
import java.util.Map;

/**
 * Raw Materials (Chapter 9A).
 *
 * The plain data bag {@link DecisionContextBuilder} hands to {@link
 * DecisionContextAssembler}: one field per module the chapter brief asks
 * the Builder to gather from, completely unmerged and unvalidated. This
 * record itself contains no logic -- it exists so "collecting" (Builder)
 * and "merging into an immutable, derived-field-populated DecisionContext"
 * (Assembler + Factory) are two separate, independently testable steps
 * that still only pass one object between them.
 */
public record RawMaterials(
        Long studentId,
        SessionSnapshot sessionSnapshot,
        Concept currentConcept,
        PredictionResponse prediction,
        ExplainabilityRecord explanation,
        StudentLearningProfile learningProfile,
        MemoryContext memoryContext,
        KnowledgeGraphSummary knowledgeGraph,
        List<TimelineDTO> behaviorTimeline,
        Map<String, Double> featureSummary,
        Map<String, Object> sessionMetadata
) {
}
