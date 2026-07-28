package com.smart.tutor.service.agent;

import com.smart.tutor.model.Concept;

public record InterviewAgentInput(
        Concept concept,
        double masteryScore,
        int count
) {}
