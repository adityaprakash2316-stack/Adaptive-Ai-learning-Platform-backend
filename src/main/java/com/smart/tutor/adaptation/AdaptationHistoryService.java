package com.smart.tutor.adaptation;

import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdaptationHistoryService {

    private final AdaptationHistoryRepository repository;

    public AdaptationHistoryService(AdaptationHistoryRepository repository) {
        this.repository = repository;
    }

    public AdaptationHistory record(AdaptationContext context, AdaptationResult result) {
        AdaptationHistory history = new AdaptationHistory();
        history.setAdaptationId(result.adaptationId());
        history.setTutorSessionId(context.tutorSessionId());
        history.setStudentId(result.studentId());
        history.setSessionId(context.sessionId());
        history.setAdaptationState(result.updatedMemorySummary().state().name());
        history.setOverallSessionPerformance(result.updatedMemorySummary().overallSessionPerformance());
        history.setStrengths(result.knowledgeGraphChanges().conceptsReinforced());
        history.setImprovementAreas(result.knowledgeGraphChanges().conceptsFlaggedWeak());
        history.setMotivationScoreAfter(result.updatedLearningProfile().motivationScoreAfter());
        history.setPersistenceScoreAfter(result.updatedLearningProfile().persistenceScoreAfter());
        history.setBehaviorId(result.behaviorUpdates().behaviorId());
        history.setFeatureStoreId(result.featureUpdates().featureStoreId());
        history.setAdaptationHeadline(result.adaptationSummary().headline());
        return repository.save(history);
    }

    public List<AdaptationHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<AdaptationHistory> forSession(String tutorSessionId) {
        return repository.findByTutorSessionIdOrderByCreatedAtAsc(tutorSessionId);
    }

    public List<AdaptationHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public AdaptationStatistics statistics() {
        List<AdaptationHistory> latestPerSession = repository.findLatestAdaptationPerSession();
        if (latestPerSession.isEmpty()) {
            return AdaptationStatistics.empty();
        }
        long total = latestPerSession.size();
        double averagePerformance = latestPerSession.stream()
                .mapToDouble(AdaptationHistory::getOverallSessionPerformance)
                .average()
                .orElse(0.0);
        Map<String, Long> stateDistribution = latestPerSession.stream()
                .collect(Collectors.groupingBy(AdaptationHistory::getAdaptationState, Collectors.counting()));
        return new AdaptationStatistics(total, averagePerformance, stateDistribution);
    }
}
