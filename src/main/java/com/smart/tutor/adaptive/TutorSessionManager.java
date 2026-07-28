package com.smart.tutor.adaptive;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tutor Session Manager (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Creates / Starts / Pauses / Resumes / Ends Tutor Sessions" (chapter brief's CREATE PACKAGE
 * list, describing this class). The single, live, in-memory source of truth for every {@link
 * TutorSession} currently in flight -- the "what's happened since this process started" half of
 * the same live-vs-durable split {@code ExecutionMetrics} and {@code ExecutionHistoryService}
 * establish in Chapter 9F, with {@code TutorHistoryService} playing {@code
 * ExecutionHistoryService}'s durable role once a session ends.
 *
 * <p>Backed by a {@link ConcurrentHashMap} rather than a database table -- required by the
 * brief's QUALITY REQUIREMENTS section ("Thread-safe implementation") and appropriate here
 * because a {@link TutorSession} is inherently transient scratch state for an in-progress
 * conversation, not a durable record; {@code TutorHistoryService} is what persists a session once
 * it reaches a terminal {@link TutorStatus}. This class never removes a session from the map on
 * its own initiative (even after {@link TutorStatus#COMPLETED} or {@link
 * TutorStatus#CANCELLED}), so {@code GET /api/v1/tutor/session/{sessionId}} keeps working for a
 * short time after a session ends; eviction policy is left to a future batch.
 *
 * <p>Holds no reference to {@link AdaptiveTutorEngine} or {@link TutorLifecycleManager} -- this
 * class is pure storage, exactly the way a repository never contains business logic. {@code
 * AdaptiveTutorService} is the only caller expected to read a session out, hand it to {@link
 * AdaptiveTutorEngine}, and write the result back in via {@link #save(TutorSession)}.
 */
@Component
public class TutorSessionManager {

    private final Map<String, TutorSession> activeSessions = new ConcurrentHashMap<>();

    /** Allocates and stores a brand-new {@link TutorSession} for {@code context}. */
    public TutorSession create(TutorContext context) {
        TutorSession session = TutorSession.create(context);
        activeSessions.put(session.tutorSessionId(), session);
        return session;
    }

    /** Replaces the stored copy of a session with a newer one -- called once per {@link
     * AdaptiveTutorEngine#execute(TutorSession, TutorLifecycleManager.Action)} outcome. */
    public TutorSession save(TutorSession session) {
        activeSessions.put(session.tutorSessionId(), session);
        return session;
    }

    public Optional<TutorSession> find(String tutorSessionId) {
        return Optional.ofNullable(activeSessions.get(tutorSessionId));
    }

    /** Throws rather than returning empty -- most callers (every {@code AdaptiveTutorService}
     * lifecycle method) require an existing session to proceed and would otherwise have to
     * re-implement the same not-found handling themselves. */
    public TutorSession require(String tutorSessionId) {
        return find(tutorSessionId).orElseThrow(
                () -> new IllegalArgumentException("No active tutor session with id " + tutorSessionId));
    }

    public int activeCount() {
        return activeSessions.size();
    }
}
