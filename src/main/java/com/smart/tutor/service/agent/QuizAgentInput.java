package com.smart.tutor.service.agent;

import com.smart.tutor.model.Concept;

public record QuizAgentInput(
        Concept concept,
        double masteryScore,
        int count,
        String requestedType // nullable
) {}
