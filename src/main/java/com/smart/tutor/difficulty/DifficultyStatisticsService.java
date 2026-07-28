package com.smart.tutor.difficulty;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DifficultyStatisticsService {

    private final DifficultyHistoryRepository repository;

    public DifficultyStatisticsService(DifficultyHistoryRepository repository) {
        this.repository = repository;
    }

    public DifficultyStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return DifficultyStatistics.empty();
        }
        double averageChallengeScore = orZero(repository.averageChallengeScoreValue());
        double averageConfidence = orZero(repository.averageConfidenceValue());
        Map<String, Long> difficultyDistribution = toMap(repository.difficultyDistributionRaw());
        Map<String, Long> challengeScoreDistribution = toMap(repository.challengeScoreDistributionRaw());

        return new DifficultyStatistics(total, averageChallengeScore, averageConfidence, difficultyDistribution,
                challengeScoreDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
