package com.smart.tutor.adaptive;

import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Tutor History Service (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Store Tutor History" (chapter brief's SESSION RESPONSIBILITIES section). Maps an ended
 * {@link TutorSession} onto a durable {@code TutorHistory} row and saves it, and turns raw {@code
 * TutorHistoryRepository} aggregates into a {@link TutorStatistics}. Mirrors {@code
 * ExecutionHistoryService}'s shape exactly, including treating {@code null} repository averages
 * (no rows yet) as {@code 0.0} rather than {@code NaN}.
 *
 * <p>{@link #record(TutorSession)} is only ever expected to be called once a session reaches a
 * terminal {@link TutorStatus} ({@link TutorStatus#COMPLETED} or {@link TutorStatus#CANCELLED});
 * {@code AdaptiveTutorService} is responsible for making that call at the right time, this class
 * has no opinion on when it happens.
 */
@Service
public class TutorHistoryService {

    private final TutorHistoryRepository repository;

    public TutorHistoryService(TutorHistoryRepository repository) {
        this.repository = repository;
    }

    public TutorHistory record(TutorSession session) {
        TutorState state = session.state();
        TutorHistory history = new TutorHistory();
        history.setTutorSessionId(session.tutorSessionId());
        history.setExecutionPlanId(session.context().executionPlanId());
        history.setStudentId(session.studentId());
        history.setSessionId(session.sessionId());
        history.setFinalStatus(state.status().name());
        history.setTotalSteps(state.totalSteps());
        history.setCurrentStepAtEnd(state.currentStepIndex() + 1);
        history.setCompletionPercentage(state.completionPercentage());
        history.setStartedAt(session.createdAt());
        history.setEndedAt(session.updatedAt() != null ? session.updatedAt() : LocalDateTime.now());
        return repository.save(history);
    }

    public List<TutorHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<TutorHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public TutorStatistics statistics() {
        long total = repository.count();
        if (total == 0) {
            return TutorStatistics.empty();
        }
        Double averageCompletion = repository.averageCompletionPercentage();
        long completedCount = repository.countByFinalStatus(TutorStatus.COMPLETED.name());
        long cancelledCount = repository.countByFinalStatus(TutorStatus.CANCELLED.name());

        Map<String, Long> distribution = Map.of(
                TutorStatus.COMPLETED.name(), completedCount,
                TutorStatus.CANCELLED.name(), cancelledCount);
        return new TutorStatistics(total, averageCompletion == null ? 0.0 : averageCompletion, distribution);
    }
}
