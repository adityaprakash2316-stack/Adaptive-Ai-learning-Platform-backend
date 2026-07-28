package com.smart.tutor.feedback;

import com.smart.tutor.model.FeedbackAudit;
import com.smart.tutor.repository.FeedbackAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Feedback Audit Service (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Fronts {@link FeedbackAuditRepository} the same way {@code ExecutionAuditService} fronts
 * {@code ExecutionAuditRepository} in Chapter 9F: writes one {@link FeedbackAudit} row per
 * tutoring session's feedback track (see {@link FeedbackAudit}'s own class-level docs on
 * granularity), aggregating over every {@code FeedbackHistory} row recorded for that {@code
 * tutorSessionId}.
 *
 * <p><b>Wiring note:</b> mirrors {@code ExecutionAuditService}'s own "not yet wired in" posture --
 * {@code FeedbackService#generate} does not currently call {@link #record} on session completion.
 * This service is otherwise complete and ready to be called with {@code
 * auditService.record(tutorSessionId, studentId, sessionId, sessionHistory)} once wiring that in
 * is a reviewed, explicit follow-up change.
 */
@Service
public class FeedbackAuditService {

    private final FeedbackAuditRepository repository;

    public FeedbackAuditService(FeedbackAuditRepository repository) {
        this.repository = repository;
    }

    /**
     * Builds and persists one {@link FeedbackAudit} row summarizing every {@code FeedbackHistory}
     * row generated so far for {@code tutorSessionId}. {@code sessionHistory} is expected to be
     * every {@code FeedbackHistory} row for this session, in generation order (e.g. from {@code
     * FeedbackHistoryService#forSession(String)}) -- this method never queries the repository
     * itself, keeping it a pure function of its inputs, mirroring {@code
     * ExecutionAuditService#record}'s own pure-function-of-an-already-built-value shape.
     */
    public FeedbackAudit record(String tutorSessionId, Long studentId, Long sessionId,
                                 List<com.smart.tutor.model.FeedbackHistory> sessionHistory) {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(sessionHistory, "sessionHistory");

        int feedbackCount = sessionHistory.size();
        double averageConfidence = sessionHistory.stream()
                .mapToDouble(com.smart.tutor.model.FeedbackHistory::getFeedbackConfidenceOverall)
                .average()
                .orElse(0.0);
        long achievementRecognitionCount = sessionHistory.stream()
                .filter(row -> FeedbackResult.FeedbackType.ACHIEVEMENT_RECOGNITION.name().equals(row.getFeedbackType()))
                .count();
        long improvementFlagCount = sessionHistory.stream()
                .mapToLong(row -> row.getImprovementAreas().size())
                .sum();
        String finalReflectionState = sessionHistory.isEmpty()
                ? ReflectionState.DEVELOPING.name()
                : sessionHistory.get(sessionHistory.size() - 1).getReflectionState();

        FeedbackAudit audit = new FeedbackAudit();
        audit.setTutorSessionId(tutorSessionId);
        audit.setStudentId(studentId);
        audit.setSessionId(sessionId);
        audit.setFeedbackCount(feedbackCount);
        audit.setAverageFeedbackConfidence(averageConfidence);
        audit.setAchievementRecognitionCount((int) achievementRecognitionCount);
        audit.setImprovementFlagCount((int) improvementFlagCount);
        audit.setFinalReflectionState(finalReflectionState);
        return repository.save(audit);
    }

    public List<FeedbackAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<FeedbackAudit> forSession(String tutorSessionId) {
        return repository.findByTutorSessionIdOrderByCreatedAtDesc(tutorSessionId);
    }

    public List<FeedbackAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
