package com.smart.tutor.service.agent;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;

import java.util.List;

public record FeedbackAgentInput(
        Concept concept,
        TutoringSession session,
        StudentMemoryContext memory,
        List<String> sessionTranscript // flattened "role: message" lines
) {}
