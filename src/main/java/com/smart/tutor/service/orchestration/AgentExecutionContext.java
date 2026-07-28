package com.smart.tutor.service.orchestration;

/**
 * Carries just enough identity (who / what session / what concept) for
 * AgentOrchestrator to tag an ExplainabilityRecord. Any field can be null
 * -- e.g. AnalyticsAgent runs are platform-wide and have no single
 * studentId/sessionId/conceptId.
 */
public record AgentExecutionContext(Long studentId, Long sessionId, Long conceptId) {

    public static AgentExecutionContext of(Long studentId, Long sessionId, Long conceptId) {
        return new AgentExecutionContext(studentId, sessionId, conceptId);
    }

    public static AgentExecutionContext forStudent(Long studentId) {
        return new AgentExecutionContext(studentId, null, null);
    }

    public static AgentExecutionContext platformWide() {
        return new AgentExecutionContext(null, null, null);
    }
}
