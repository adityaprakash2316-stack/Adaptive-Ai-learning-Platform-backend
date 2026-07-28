package com.smart.tutor.service.agent;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;

public record VerificationAgentInput(
        Concept concept,
        TutoringSession session,
        StudentMemoryContext memory,
        String studentAnswer,
        String tutorPlanContext // structured Reasoning/Diagnosis/Strategy summary, null if not built yet for this student
) {
    // Convenience constructor for existing callers with no tutor plan wired up.
    public VerificationAgentInput(Concept concept, TutoringSession session, StudentMemoryContext memory,
                                   String studentAnswer) {
        this(concept, session, memory, studentAnswer, null);
    }
}
