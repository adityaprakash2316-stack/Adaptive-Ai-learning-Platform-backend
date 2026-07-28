package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class StudyPatternAnalyzer {

    public Result analyze(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");

        List<LocalDateTime> sessionStarts = context.tutorSessions().stream()
                .map(PersonalizationContext.TutorSessionSnapshot::startedAt)
                .filter(Objects::nonNull)
                .sorted(Comparator.naturalOrder())
                .toList();

        double sessionFrequencyPerWeek = context.studyFrequency() > 0.0 ? context.studyFrequency() * 7.0
                : estimateFrequencyPerWeek(sessionStarts);

        double averageSessionDurationMinutes = averageDurationMinutes(context.tutorSessions());
        double consistencyScore = consistency(sessionStarts);
        TimeOfDay preferredTimeOfDay = dominantTimeOfDay(sessionStarts);

        Map<TimeOfDay, Double> performanceByTimeOfDay = performanceByTimeOfDay(context.interactions());
        TimeOfDay bestPerformingTimeOfDay = bestPerformingTimeOfDay(performanceByTimeOfDay);

        double confidenceValue = sessionStarts.isEmpty() ? 0.2 : Math.min(1.0, 0.3 + (sessionStarts.size() / 20.0));

        return new Result(preferredTimeOfDay, sessionFrequencyPerWeek, averageSessionDurationMinutes,
                consistencyScore, performanceByTimeOfDay, bestPerformingTimeOfDay,
                PersonalizationConfidence.of(confidenceValue));
    }

    private double estimateFrequencyPerWeek(List<LocalDateTime> sessionStarts) {
        if (sessionStarts.size() < 2) {
            return sessionStarts.isEmpty() ? 0.0 : 1.0;
        }
        LocalDateTime first = sessionStarts.get(0);
        LocalDateTime last = sessionStarts.get(sessionStarts.size() - 1);
        long days = Math.max(1, Duration.between(first, last).toDays());
        return (sessionStarts.size() / (double) days) * 7.0;
    }

    private double averageDurationMinutes(List<PersonalizationContext.TutorSessionSnapshot> sessions) {
        return sessions.stream()
                .filter(s -> s.startedAt() != null && s.endedAt() != null)
                .mapToLong(s -> Duration.between(s.startedAt(), s.endedAt()).toMinutes())
                .average()
                .orElse(0.0);
    }

    private double consistency(List<LocalDateTime> sessionStarts) {
        if (sessionStarts.size() < 3) {
            return sessionStarts.isEmpty() ? 0.0 : 0.5;
        }
        List<Long> gapsInHours = new ArrayList<>();
        for (int i = 1; i < sessionStarts.size(); i++) {
            gapsInHours.add(Duration.between(sessionStarts.get(i - 1), sessionStarts.get(i)).toHours());
        }
        double mean = gapsInHours.stream().mapToLong(Long::longValue).average().orElse(0.0);
        if (mean == 0.0) {
            return 1.0;
        }
        double variance = gapsInHours.stream().mapToDouble(g -> Math.pow(g - mean, 2)).average().orElse(0.0);
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = stdDev / mean;
        return Math.max(0.0, Math.min(1.0, 1.0 - coefficientOfVariation));
    }

    private TimeOfDay dominantTimeOfDay(List<LocalDateTime> sessionStarts) {
        if (sessionStarts.isEmpty()) {
            return TimeOfDay.UNKNOWN;
        }
        long morning = sessionStarts.stream().filter(t -> t.getHour() >= 5 && t.getHour() < 12).count();
        long afternoon = sessionStarts.stream().filter(t -> t.getHour() >= 12 && t.getHour() < 17).count();
        long evening = sessionStarts.stream().filter(t -> t.getHour() >= 17 && t.getHour() < 22).count();
        long night = sessionStarts.stream().filter(t -> t.getHour() >= 22 || t.getHour() < 5).count();

        long max = Math.max(Math.max(morning, afternoon), Math.max(evening, night));
        if (max == morning) {
            return TimeOfDay.MORNING;
        }
        if (max == afternoon) {
            return TimeOfDay.AFTERNOON;
        }
        if (max == evening) {
            return TimeOfDay.EVENING;
        }
        return TimeOfDay.NIGHT;
    }

    private TimeOfDay bucketOf(LocalDateTime timestamp) {
        int hour = timestamp.getHour();
        if (hour >= 5 && hour < 12) {
            return TimeOfDay.MORNING;
        }
        if (hour >= 12 && hour < 17) {
            return TimeOfDay.AFTERNOON;
        }
        if (hour >= 17 && hour < 22) {
            return TimeOfDay.EVENING;
        }
        return TimeOfDay.NIGHT;
    }

    private Map<TimeOfDay, Double> performanceByTimeOfDay(List<PersonalizationContext.InteractionSnapshot> interactions) {
        Map<TimeOfDay, List<Double>> buckets = new EnumMap<>(TimeOfDay.class);
        for (PersonalizationContext.InteractionSnapshot interaction : interactions) {
            if (interaction.createdAt() == null) {
                continue;
            }
            TimeOfDay bucket = bucketOf(interaction.createdAt());
            buckets.computeIfAbsent(bucket, k -> new ArrayList<>()).add(interaction.accuracyScore());
        }
        Map<TimeOfDay, Double> averages = new EnumMap<>(TimeOfDay.class);
        for (Map.Entry<TimeOfDay, List<Double>> entry : buckets.entrySet()) {
            double average = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            averages.put(entry.getKey(), average);
        }
        return averages;
    }

    private TimeOfDay bestPerformingTimeOfDay(Map<TimeOfDay, Double> performanceByTimeOfDay) {
        return performanceByTimeOfDay.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(TimeOfDay.UNKNOWN);
    }

    public enum TimeOfDay { MORNING, AFTERNOON, EVENING, NIGHT, UNKNOWN }

    public record Result(TimeOfDay preferredTimeOfDay, double sessionFrequencyPerWeek,
                          double averageSessionDurationMinutes, double consistencyScore,
                          Map<TimeOfDay, Double> performanceByTimeOfDay, TimeOfDay bestPerformingTimeOfDay,
                          PersonalizationConfidence confidence) {
    }
}
