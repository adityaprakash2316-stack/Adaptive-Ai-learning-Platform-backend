package com.smart.tutor.service.agent;

import com.smart.tutor.model.Concept;

public record MisconceptionAgentInput(
        Concept concept,
        String studentStatement,
        String detectedMisconception // e.g. "Missing base case", already flagged by hint/verification agent
) {}
