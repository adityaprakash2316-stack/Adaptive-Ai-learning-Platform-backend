package com.smart.tutor.interaction;

import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.repository.InteractionHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Interaction History Service (Chapter 10D -- Student Interaction Engine).
 *
 * <p>"Store Interaction History" (chapter brief's STORE section). Maps one evaluated interaction
 * onto a durable {@code InteractionHistory} row and saves it, and turns raw {@code
 * InteractionHistoryRepository} reads into an {@link InteractionStatistics}. Mirrors {@code
 * ConversationHistoryService}'s shape from Chapter 10B: {@link #statistics()} first collapses
 * every session down to its single latest-interaction row via {@link
 * com.smart.tutor.repository.InteractionHistoryRepository#findLatestInteractionPerSession()},
 * then aggregates in Java -- an average and a group-by that would otherwise need a correlated
 * subquery nested inside a further aggregate, which plain JPQL does not express cleanly.
 *
 * <p>{@link #record} is expected to be called by {@link InteractionService} after every {@code
 * StudentInteractionEngine#evaluate} call that actually produced a new evaluation, not only at
 * session end -- mirroring {@code ConversationHistoryService#record}'s own per-turn cadence in
 * Chapter 10B.
 */
@Service
public class InteractionHistoryService {

    private final InteractionHistoryRepository repository;

    public InteractionHistoryService(InteractionHistoryRepository repository) {
        this.repository = repository;
    }

    public InteractionHistory record(String tutorSessionId, InteractionContext context,
                                      InteractionEvaluation evaluation, InteractionState state,
                                      InteractionResult result) {
        InteractionHistory history = new InteractionHistory();
        history.setInteractionId(result.interactionId());
        history.setTutorSessionId(tutorSessionId);
        history.setStudentId(result.studentId());
        history.setSessionId(result.sessionId());
        history.setInteractionNumber(state.interactionCount());
        history.setCurrentExecutionStep(result.currentStep());
        history.setLessonType(result.currentLesson() == null ? null : result.currentLesson().name());
        history.setCorrectness(evaluation.correctness().name());
        history.setInteractionScore(evaluation.overallScore().value());
        history.setAccuracyScore(evaluation.accuracyScore().value());
        history.setConfidenceScore(evaluation.confidence().value());
        history.setEngagementScore(evaluation.engagementScore().value());
        history.setParticipationScore(evaluation.participationScore().value());
        history.setCompletionScore(evaluation.completionScore().value());
        history.setAttemptNumber(context.attemptNumber());
        history.setResponseTimeMillis(context.responseTimeMillis());
        history.setSummaryHeadline(result.summary().headline());
        return repository.save(history);
    }

    public List<InteractionHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<InteractionHistory> forSession(String tutorSessionId) {
        return repository.findByTutorSessionIdOrderByInteractionNumberAsc(tutorSessionId);
    }

    public List<InteractionHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public InteractionStatistics statistics() {
        List<InteractionHistory> latestPerSession = repository.findLatestInteractionPerSession();
        if (latestPerSession.isEmpty()) {
            return InteractionStatistics.empty();
        }

        long total = latestPerSession.size();
        double averageInteractionScore = latestPerSession.stream()
                .mapToDouble(InteractionHistory::getInteractionScore)
                .average()
                .orElse(0.0);
        Map<String, Long> distribution = latestPerSession.stream()
                .collect(Collectors.groupingBy(InteractionHistory::getCorrectness, Collectors.counting()));

        return new InteractionStatistics(total, averageInteractionScore, distribution);
    }
}
