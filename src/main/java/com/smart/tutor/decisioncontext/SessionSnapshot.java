package com.smart.tutor.decisioncontext;

import com.smart.tutor.model.TutoringSession;

/**
 * Session Snapshot (Chapter 9A).
 *
 * A read-only copy of the {@link TutoringSession} fields the Decision
 * Context actually needs, taken at the moment the context was built.
 * Deliberately NOT a reference to the live JPA entity -- DecisionContext
 * must stay immutable and safe to cache/hand to Chapter 9B without
 * anyone accidentally mutating session state through it (and without an
 * open persistence-context/lazy-loading concern once the original
 * request finishes).
 */
public record SessionSnapshot(
        Long sessionId,
        Long conceptId,
        TutoringSession.Status status,
        int hintLevel,
        int attemptCount,
        int verificationRound
) {
    public static SessionSnapshot of(TutoringSession session) {
        if (session == null) return null;
        return new SessionSnapshot(
                session.getId(), session.getConceptId(), session.getStatus(),
                session.getHintLevel(), session.getAttemptCount(), session.getVerificationRound());
    }
}
