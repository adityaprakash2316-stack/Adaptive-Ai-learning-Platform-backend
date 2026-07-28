package com.smart.tutor.decisionintelligence;

import com.smart.tutor.model.DecisionHistory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DecisionIntelligenceDashboardService {

    private final DecisionHistoryService historyService;

    public DecisionIntelligenceDashboardService(DecisionHistoryService historyService) {
        this.historyService = historyService;
    }

    public DecisionIntelligenceDashboard build() {
        List<DecisionHistory> recent = historyService.recent();

        Map<String, Long> actionDistribution = recent.stream()
                .collect(Collectors.groupingBy(DecisionHistory::getChosenAction, LinkedHashMap::new, Collectors.counting()));

        Map<String, Long> bandDistribution = recent.stream()
                .collect(Collectors.groupingBy(DecisionHistory::getConfidenceBand, LinkedHashMap::new, Collectors.counting()));

        double avgConfidence = recent.stream().mapToDouble(DecisionHistory::getConfidenceScore).average().orElse(0.0);

        return new DecisionIntelligenceDashboard(recent.size(), actionDistribution, avgConfidence, bandDistribution,
                LocalDateTime.now());
    }
}
