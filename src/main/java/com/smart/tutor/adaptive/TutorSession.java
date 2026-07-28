package com.smart.tutor.adaptive;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Tutor Session (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>The aggregate root of this chapter: one tutoring session executing one {@code
 * ExecutionPlan}. Immutable, like every domain record in {@code com.smart.tutor.execution} and
 * {@code com.smart.tutor.planning} -- every state change ({@code start}, {@code pause}, {@code
 * resume}, {@code end}) produces a <em>new</em> {@code TutorSession} via {@link
 * #withState(TutorState, TutorResponse)} rather than mutating this one in place. {@code
 * TutorSessionManager} is the component that holds the single, current, live copy of a given
 * session and is responsible for replacing its map entry with each new copy -- this record has no
 * concept of "the" session, only "a" session at one point in time.
 *
 * <p>{@link #responses()} is this session's own in-memory turn history -- bounded to what has
 * happened since the session was created, distinct from the durable {@code TutorHistory} row
 * {@code TutorHistoryService} writes once, on session end. Kept here (rather than only in {@code
 * TutorHistory}) so {@code GET /api/v1/tutor/session/{sessionId}} can answer "what has this
 * session done so far" without a database round trip for an in-flight session.
 */
public record TutorSession(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        TutorContext context,
        TutorState state,
        List<TutorResponse> responses,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public TutorSession {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        responses = responses == null ? List.of() : List.copyOf(responses);
    }

    /**
     * Allocates a brand-new session in {@link TutorStatus#CREATED} for the given {@link
     * TutorContext}, with no responses recorded yet. {@code TutorSessionManager#create} is the
     * only caller expected to invoke this -- everything after creation goes through {@link
     * #withState(TutorState, TutorResponse)} instead.
     */
    public static TutorSession create(TutorContext context) {
        Objects.requireNonNull(context, "context");
        LocalDateTime now = LocalDateTime.now();
        return new TutorSession(
                "tutor-" + UUID.randomUUID(),
                context.studentId(),
                context.sessionId(),
                context,
                TutorState.initial(context.totalSteps()),
                List.of(),
                now,
                now);
    }

    /**
     * Returns a new {@code TutorSession} with {@code newState} applied and {@code latestResponse}
     * appended to {@link #responses()}. The only way this chapter ever produces a new session
     * value -- {@link TutorLifecycleManager} calls this once per action, never mutating fields
     * directly, since there are none to mutate.
     */
    public TutorSession withState(TutorState newState, TutorResponse latestResponse) {
        Objects.requireNonNull(newState, "newState");
        Objects.requireNonNull(latestResponse, "latestResponse");
        List<TutorResponse> updatedResponses = new java.util.ArrayList<>(responses);
        updatedResponses.add(latestResponse);
        return new TutorSession(
                tutorSessionId, studentId, sessionId, context, newState,
                List.copyOf(updatedResponses), createdAt, LocalDateTime.now());
    }

    public TutorResponse latestResponse() {
        return responses.isEmpty() ? null : responses.get(responses.size() - 1);
    }
}
