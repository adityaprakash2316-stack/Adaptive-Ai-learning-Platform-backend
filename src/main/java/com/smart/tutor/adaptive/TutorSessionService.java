package com.smart.tutor.adaptive;

import com.smart.tutor.model.TutorHistory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Tutor Session Service (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Read-facing service layer over session state, mirroring the same live-vs-durable duality
 * {@code ExecutionMetricsService} establishes over {@code ExecutionMetrics}/{@code
 * ExecutionHistoryService} in Chapter 9F: {@link #current(String)} answers "what is this session
 * doing right now" from {@link TutorSessionManager}'s live registry, {@link #historyFor(Long)}
 * and {@link #recentHistory()} answer "what has already happened" from {@link
 * TutorHistoryService}'s durable rows. Backs {@code GET /api/v1/tutor/session/{sessionId}} and
 * {@code GET /api/v1/tutor/history/{studentId}}.
 *
 * <p>Deliberately thin -- unlike {@code AdaptiveTutorService}, this class never calls {@link
 * AdaptiveTutorEngine} and never mutates a session, keeping its one responsibility strictly to
 * read-side queries. Every lifecycle-changing operation (start/pause/resume/end) is {@code
 * AdaptiveTutorService}'s job.
 */
@Service
public class TutorSessionService {

    private final TutorSessionManager sessionManager;
    private final TutorHistoryService historyService;

    public TutorSessionService(TutorSessionManager sessionManager, TutorHistoryService historyService) {
        this.sessionManager = sessionManager;
        this.historyService = historyService;
    }

    /** The live, current state of an in-flight or just-ended session. Throws if no such session
     * has ever been created in this process -- callers wanting durable history for a session from
     * a previous process restart should use {@link #historyFor(Long)} instead. */
    public TutorSession current(String tutorSessionId) {
        return sessionManager.require(tutorSessionId);
    }

    public List<TutorHistory> historyFor(Long studentId) {
        return historyService.forStudent(studentId);
    }

    public List<TutorHistory> recentHistory() {
        return historyService.recent();
    }
}
