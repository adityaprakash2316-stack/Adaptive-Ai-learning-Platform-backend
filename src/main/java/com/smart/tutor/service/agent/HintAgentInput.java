package com.smart.tutor.service.agent;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;

import java.util.List;

public record HintAgentInput(
        Concept concept,
        TutoringSession session,
        StudentMemoryContext memory,
        String studentMessage,
        boolean isShortcutSeeking,
        List<String> retrievedContext, // RAG chunks, empty list if none available
        String tutorPlanContext // structured Reasoning/Diagnosis/Strategy summary, null if not built yet for this student
) {
    // Convenience constructor for callers that don't have RAG or a tutor plan wired up yet.
    public HintAgentInput(Concept concept, TutoringSession session, StudentMemoryContext memory,
                           String studentMessage, boolean isShortcutSeeking) {
        this(concept, session, memory, studentMessage, isShortcutSeeking, List.of(), null);
    }

    // Convenience constructor for callers with a tutor plan but no RAG context yet.
    public HintAgentInput(Concept concept, TutoringSession session, StudentMemoryContext memory,
                           String studentMessage, boolean isShortcutSeeking, String tutorPlanContext) {
        this(concept, session, memory, studentMessage, isShortcutSeeking, List.of(), tutorPlanContext);
    }
}
