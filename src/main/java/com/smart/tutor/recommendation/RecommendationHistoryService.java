package com.smart.tutor.recommendation;

import com.smart.tutor.model.RecommendationHistory;
import com.smart.tutor.repository.RecommendationHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendationHistoryService {

    private final RecommendationHistoryRepository repository;

    public RecommendationHistoryService(RecommendationHistoryRepository repository) {
        this.repository = repository;
    }

    public RecommendationHistory record(RecommendationResult result) {
        RecommendationHistory history = new RecommendationHistory();
        history.setRecommendationId(result.recommendationId());
        history.setStudentId(result.studentId());
        history.setPriority(result.priority().name());
        history.setScoreValue(result.score().value());
        history.setScoreBand(result.score().band().name());
        history.setConfidenceValue(result.confidence().value());
        history.setConfidenceBand(result.confidence().band().name());
        history.setTopicCount(result.recommendedTopics().size());
        history.setPracticeCount(result.recommendedPractice().size());
        history.setRevisionCount(result.recommendedRevision().size());
        history.setResourceCount(result.recommendedResources().size());
        history.setHeadline(result.summary().headline());
        history.setHighlights(result.summary().highlights());
        history.setGeneratedAt(result.timestamp());
        return repository.save(history);
    }

    public List<RecommendationHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<RecommendationHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
