package com.smart.tutor.service.agent;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;

import java.util.List;

public record KnowledgeGapAgentInput(
        Concept targetConcept,
        StudentMemoryContext memory,
        Concept weakestConcept,       // nullable -- backend-computed, source of truth
        List<Concept> recommendedPath // backend-computed, source of truth
) {}
