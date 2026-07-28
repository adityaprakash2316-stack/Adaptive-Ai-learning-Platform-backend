package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KnowledgeGapStatisticsService {

    private final KnowledgeGapHistoryRepository repository;

    public KnowledgeGapStatisticsService(KnowledgeGapHistoryRepository repository) {
        this.repository = repository;
    }

    public KnowledgeGapStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return KnowledgeGapStatistics.empty();
        }
        double averageSeverity = orZero(repository.averageSeverityValue());
        double averageConfidence = orZero(repository.averageConfidenceValue());
        Map<String, Long> severityDistribution = toMap(repository.severityDistributionRaw());

        return new KnowledgeGapStatistics(total, averageSeverity, averageConfidence, severityDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
