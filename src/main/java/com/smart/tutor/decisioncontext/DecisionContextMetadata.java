package com.smart.tutor.decisioncontext;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Decision Context Metadata (Chapter 9A).
 *
 * Bookkeeping about the DecisionContext object itself -- not about the
 * student. Every DecisionContext carries exactly one of these, created
 * fresh by {@link DecisionContextFactory} the moment a context is built
 * (or reused, with {@code cacheHit=true}, when {@link DecisionContextCache}
 * serves a previously-assembled one). Chapter 9B and the audit/metrics
 * layers key off {@code contextId} rather than (studentId, sessionId)
 * alone so two contexts built moments apart for the same student are
 * still individually traceable.
 */
public final class DecisionContextMetadata {

    private final String contextId;
    private final LocalDateTime generatedAt;
    private final Long studentId;
    private final Long sessionId;
    private final boolean cacheHit;
    private final String builderVersion;

    private DecisionContextMetadata(String contextId, LocalDateTime generatedAt, Long studentId, Long sessionId,
                                     boolean cacheHit, String builderVersion) {
        this.contextId = contextId;
        this.generatedAt = generatedAt;
        this.studentId = studentId;
        this.sessionId = sessionId;
        this.cacheHit = cacheHit;
        this.builderVersion = builderVersion;
    }

    public static DecisionContextMetadata freshlyBuilt(Long studentId, Long sessionId) {
        return new DecisionContextMetadata(
                UUID.randomUUID().toString(), LocalDateTime.now(), studentId, sessionId, false, "9A-v1");
    }

    /** Same identity as the cached original, but flagged so a caller can tell this didn't require a rebuild. */
    public DecisionContextMetadata asCacheHit() {
        return new DecisionContextMetadata(contextId, generatedAt, studentId, sessionId, true, builderVersion);
    }

    public String getContextId() { return contextId; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public Long getStudentId() { return studentId; }
    public Long getSessionId() { return sessionId; }
    public boolean isCacheHit() { return cacheHit; }
    public String getBuilderVersion() { return builderVersion; }
}
