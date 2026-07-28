package com.smart.tutor.service.behavior;

import com.smart.tutor.dto.BehaviorAnalyticsResponse;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.StudentBehaviorRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Behavior Analytics Service (Phase 2, Module 8).
 *
 * Rolls up StudentBehavior rows into the aggregate view teachers and
 * dashboards want -- distributions and averages, nothing here is a model
 * prediction. Deliberately separate from Phase 1's AnalyticsService,
 * which reads TutoringSession/StudentConceptMastery; this one reads the
 * Phase 2 behavior log specifically, so Phase 1 analytics remain
 * untouched.
 */
@Service
public class BehaviorAnalyticsService {

    private static final Set<String> NEGATIVE_LABELS = Set.of("FRUSTRATED", "CONFUSED", "NEEDS_PREREQUISITE", "LOSING_FOCUS", "GUESSING");
    private static final int WATCHLIST_SIZE = 10;
    private static final int MIN_NEGATIVE_SIGNALS_TO_WATCH = 2;

    private final StudentBehaviorRepository behaviorRepository;

    public BehaviorAnalyticsService(StudentBehaviorRepository behaviorRepository) {
        this.behaviorRepository = behaviorRepository;
    }

    public BehaviorAnalyticsResponse platformAnalytics() {
        return buildFrom(behaviorRepository.findAll());
    }

    public BehaviorAnalyticsResponse studentAnalytics(Long studentId) {
        return buildFrom(behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId));
    }

    private BehaviorAnalyticsResponse buildFrom(List<StudentBehavior> behaviors) {
        BehaviorAnalyticsResponse response = new BehaviorAnalyticsResponse();
        response.setTotalBehaviors(behaviors.size());

        response.setCountsByLabel(behaviors.stream()
                .map(StudentBehavior::getBehaviorPrediction)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(l -> l, Collectors.counting())));

        response.setCountsBySource(behaviors.stream()
                .map(StudentBehavior::getSource)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(s -> s, Collectors.counting())));

        response.setAverageConfidence(avg(behaviors, StudentBehavior::getConfidenceScore));
        response.setAverageHintLevel(avgInt(behaviors, StudentBehavior::getHintLevel));
        response.setAverageAttemptCount(avgInt(behaviors, StudentBehavior::getAttemptCount));

        response.setStudentsToWatch(buildWatchlist(behaviors));
        return response;
    }

    /** Students with repeated negative-signal labels, ranked by how many they've accumulated. */
    private List<BehaviorAnalyticsResponse.StudentWatchEntry> buildWatchlist(List<StudentBehavior> behaviors) {
        Map<Long, List<String>> byStudent = behaviors.stream()
                .filter(b -> b.getBehaviorPrediction() != null && NEGATIVE_LABELS.contains(b.getBehaviorPrediction()))
                .collect(Collectors.groupingBy(StudentBehavior::getStudentId,
                        Collectors.mapping(StudentBehavior::getBehaviorPrediction, Collectors.toList())));

        return byStudent.entrySet().stream()
                .filter(e -> e.getValue().size() >= MIN_NEGATIVE_SIGNALS_TO_WATCH)
                .map(e -> {
                    String mostCommon = e.getValue().stream()
                            .collect(Collectors.groupingBy(l -> l, Collectors.counting()))
                            .entrySet().stream()
                            .max(Map.Entry.comparingByValue())
                            .map(Map.Entry::getKey)
                            .orElse(null);
                    return new BehaviorAnalyticsResponse.StudentWatchEntry(e.getKey(), e.getValue().size(), mostCommon);
                })
                .sorted(Comparator.comparingLong(BehaviorAnalyticsResponse.StudentWatchEntry::getNegativeSignalCount).reversed())
                .limit(WATCHLIST_SIZE)
                .toList();
    }

    private Double avg(List<StudentBehavior> behaviors, java.util.function.Function<StudentBehavior, Double> extractor) {
        List<Double> values = behaviors.stream().map(extractor).filter(Objects::nonNull).toList();
        return values.isEmpty() ? null : round(values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
    }

    private Double avgInt(List<StudentBehavior> behaviors, java.util.function.Function<StudentBehavior, Integer> extractor) {
        List<Integer> values = behaviors.stream().map(extractor).filter(Objects::nonNull).toList();
        return values.isEmpty() ? null : round(values.stream().mapToInt(Integer::intValue).average().orElse(0.0));
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
