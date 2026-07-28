package com.smart.tutor.service.agent;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;

import java.util.List;

public record LearningPathAgentInput(
        Concept currentConcept,
        Concept nextConcept,       // backend-computed, source of truth
        List<Concept> studyOrder,  // backend-computed, source of truth
        StudentMemoryContext memory
) {}
