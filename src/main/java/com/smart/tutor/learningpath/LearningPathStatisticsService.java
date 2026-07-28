package com.smart.tutor.learningpath;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LearningPathStatisticsService {

    private final LearningPathHistoryRepository repository;

    public LearningPathStatisticsService(LearningPathHistoryRepository repository) {
        this.repository = repository;
    }

    public LearningPathStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return LearningPathStatistics.empty();
        }
        double averageGoalCount = orZero(repository.averageGoalCount());
        double averageMilestoneCount = orZero(repository.averageMilestoneCount());
        Map<String, Long> primaryGoalTypeDistribution = toMap(repository.primaryGoalTypeDistributionRaw());

        return new LearningPathStatistics(total, averageGoalCount, averageMilestoneCount,
                primaryGoalTypeDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
