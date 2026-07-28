package com.smart.tutor.educationalintelligence.history;

import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EducationalIntelligenceStatisticsService {

    private final EducationalIntelligenceHistoryRepository repository;

    public EducationalIntelligenceStatisticsService(EducationalIntelligenceHistoryRepository repository) {
        this.repository = repository;
    }

    public EducationalIntelligenceStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return EducationalIntelligenceStatistics.empty();
        }

        double averageEducationalScore = orZero(repository.averageEducationalScoreValue());
        double averageCompleteness = orZero(repository.averageConfidenceCompletenessRatio());

        Map<String, Long> educationalScoreBandDistribution = toMap(repository.educationalScoreBandDistributionRaw());
        Map<String, Long> learningReadinessDistribution = toMap(repository.learningReadinessDistributionRaw());

        return new EducationalIntelligenceStatistics(total, averageEducationalScore, averageCompleteness,
                educationalScoreBandDistribution, learningReadinessDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
