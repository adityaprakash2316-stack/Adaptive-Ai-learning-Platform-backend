package com.smart.tutor.reflection;

import com.smart.tutor.repository.ReflectionHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReflectionStatisticsService {

    private final ReflectionHistoryRepository repository;

    public ReflectionStatisticsService(ReflectionHistoryRepository repository) {
        this.repository = repository;
    }

    public ReflectionStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return ReflectionStatistics.empty();
        }
        double averageReflectionScore = orZero(repository.averageReflectionScoreValue());
        double averageConfidence = orZero(repository.averageConfidenceValue());

        Map<String, Long> reflectionScoreBandDistribution = toMap(repository.reflectionScoreBandDistributionRaw());

        return new ReflectionStatistics(total, averageReflectionScore, averageConfidence,
                reflectionScoreBandDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
