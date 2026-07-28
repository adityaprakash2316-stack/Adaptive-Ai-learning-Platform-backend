package com.smart.tutor.feedback;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * Feedback History Service (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Store Feedback History" (chapter brief's STORE section). Maps one generated {@link
 * FeedbackResult} onto a durable {@link FeedbackHistory} row and saves it, and turns raw {@code
 * FeedbackHistoryRepository} reads into a {@link FeedbackStatistics}. Mirrors {@code
 * InteractionHistoryService}'s shape from Chapter 10D: {@link #statistics()} first collapses
 * every session down to its single latest-feedback row via {@link
 * FeedbackHistoryRepository#findLatestFeedbackPerSession()}, then aggregates in Java.
 *
 * <p>{@link #record} is expected to be called by {@link FeedbackService} after every {@code
 * FeedbackEngine#generate} call, mirroring {@code InteractionHistoryService#record}'s own
 * per-generation cadence in Chapter 10D.
 */
@Service
public class FeedbackHistoryService {
    private final FeedbackHistoryRepository repository;
    public FeedbackHistoryService(FeedbackHistoryRepository repository) {
        this.repository = repository;
    }
    public FeedbackHistory record(ReflectionContext context, ReflectionProfile profile, FeedbackResult result) {
        FeedbackHistory history = new FeedbackHistory();
        history.setFeedbackId(result.feedbackId());
        history.setTutorSessionId(context.tutorSessionId());
        history.setInteractionId(context.interactionId());
        history.setStudentId(result.studentId());
        history.setSessionId(result.sessionId());
        history.setFeedbackType(result.feedbackType().name());
        history.setReflectionState(profile.state().name());
        history.setFeedbackMessage(result.feedbackMessage());
        history.setMotivationMessage(result.motivationMessage());
        history.setStrengths(result.strengths());
        history.setImprovementAreas(result.improvementAreas());
        history.setNextRecommendation(result.nextRecommendation().recommendation());
        history.setSessionSummary(result.sessionSummary());
        history.setFeedbackConfidenceOverall(result.feedbackConfidence().overall());
        history.setCurrentSessionPerformance(profile.currentSessionPerformance());
        return repository.save(history);
    }
    public List<FeedbackHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }
    public List<FeedbackHistory> forSession(String tutorSessionId) {
        return repository.findByTutorSessionIdOrderByCreatedAtAsc(tutorSessionId);
    }
    public List<FeedbackHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
    public FeedbackStatistics statistics() {
        List<FeedbackHistory> latestPerSession = repository.findLatestFeedbackPerSession();
        if (latestPerSession.isEmpty()) {
            return FeedbackStatistics.empty();
        }
        long total = latestPerSession.size();
        double averageConfidence = latestPerSession.stream()
                .mapToDouble(FeedbackHistory::getFeedbackConfidenceOverall)
                .average()
                .orElse(0.0);
        double averageSessionPerformance = latestPerSession.stream()
                .mapToDouble(FeedbackHistory::getCurrentSessionPerformance)
                .average()
                .orElse(0.0);
        Map<String, Long> typeDistribution = latestPerSession.stream()
                .collect(Collectors.groupingBy(FeedbackHistory::getFeedbackType, Collectors.counting()));
        return new FeedbackStatistics(total, averageConfidence, averageSessionPerformance, typeDistribution);
    }
}
