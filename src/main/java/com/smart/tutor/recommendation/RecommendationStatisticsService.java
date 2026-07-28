package com.smart.tutor.recommendation;

import com.smart.tutor.repository.RecommendationHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RecommendationStatisticsService {

    private final RecommendationHistoryRepository repository;

    public RecommendationStatisticsService(RecommendationHistoryRepository repository) {
        this.repository = repository;
    }

    public RecommendationStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return RecommendationStatistics.empty();
        }
        double averageScore = orZero(repository.averageScoreValue());
        double averageConfidence = orZero(repository.averageConfidenceValue());
        Map<String, Long> priorityDistribution = toMap(repository.priorityDistributionRaw());

        return new RecommendationStatistics(total, averageScore, averageConfidence, priorityDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
