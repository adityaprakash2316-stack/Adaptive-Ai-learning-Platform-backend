package com.smart.tutor.decisioncontext.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Validate Decision Context Request (Chapter 9A).
 *
 * Body shape for {@code POST /api/v1/decision/context/validate}:
 * re-validates the most recently built-or-served DecisionContext for
 * {@code studentId} without going back through
 * DecisionContextBuilder/Assembler/Factory. {@code contextId} is
 * accepted for forward-compatibility with a future contextId-keyed
 * lookup (e.g. once contexts are also indexed by id in
 * DecisionContextAudit) but is not required for this chapter's
 * in-memory "latest per student" lookup.
 */
public class ValidateDecisionContextRequest {

    @NotNull
    private Long studentId;

    private Long sessionId;

    private String contextId;

    public ValidateDecisionContextRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getContextId() { return contextId; }
    public void setContextId(String contextId) { this.contextId = contextId; }
}
