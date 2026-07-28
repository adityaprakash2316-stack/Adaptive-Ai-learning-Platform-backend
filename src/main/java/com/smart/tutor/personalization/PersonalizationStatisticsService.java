package com.smart.tutor.personalization;

import com.smart.tutor.repository.PersonalizationHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PersonalizationStatisticsService {

    private final PersonalizationHistoryRepository repository;

    public PersonalizationStatisticsService(PersonalizationHistoryRepository repository) {
        this.repository = repository;
    }

    public PersonalizationStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return PersonalizationStatistics.empty();
        }
        double averageConfidence = orZero(repository.averageConfidenceValue());

        Map<String, Long> learningStyleDistribution = toMap(repository.learningStyleDistributionRaw());
        Map<String, Long> preferredPaceDistribution = toMap(repository.preferredPaceDistributionRaw());

        return new PersonalizationStatistics(total, averageConfidence, learningStyleDistribution,
                preferredPaceDistribution);
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
