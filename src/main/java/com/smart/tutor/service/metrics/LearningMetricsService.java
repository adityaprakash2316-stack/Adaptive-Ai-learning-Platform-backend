package com.smart.tutor.service.metrics;

import com.smart.tutor.dto.LearningMetricsDTO;
import com.smart.tutor.event.BehaviorEventPublisher;
import com.smart.tutor.event.LearningMetricUpdatedEvent;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.repository.StudentBehaviorRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.repository.TutoringSessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Learning Metrics Service (Phase 2, Chapter 6 dashboard extension).
 *
 * Stateless calculator: reads StudentBehavior / StudentConceptMastery /
 * TutoringSession and returns a fresh LearningMetricsDTO every call --
 * nothing is persisted here, so there's no upsert-vs-history question to
 * answer the way there is for StudentLearningProfile. Every metric is a
 * deterministic aggregate or heuristic over real rows; none of it is a
 * model prediction (see IMPLEMENTATION RULES: no ML in Phase 2).
 */
@Service
public class LearningMetricsService {

    private static final double STRONG_THRESHOLD = 0.7;
    private static final int FORGETTING_LOOKBACK_DAYS = 14;
    private static final int MIN_HISTORY_FOR_TREND = 4;

    private final StudentBehaviorRepository behaviorRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final TutoringSessionRepository sessionRepository;
    private final BehaviorEventPublisher eventPublisher;

    public LearningMetricsService(StudentBehaviorRepository behaviorRepository,
                                   StudentConceptMasteryRepository masteryRepository,
                                   TutoringSessionRepository sessionRepository,
                                   BehaviorEventPublisher eventPublisher) {
        this.behaviorRepository = behaviorRepository;
        this.masteryRepository = masteryRepository;
        this.sessionRepository = sessionRepository;
        this.eventPublisher = eventPublisher;
    }

    public LearningMetricsDTO computeFor(Long studentId) {
        List<StudentBehavior> behaviors = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);
        List<StudentConceptMastery> masteries = masteryRepository.findByStudentId(studentId);
        List<TutoringSession> sessions = sessionRepository.findByStudentId(studentId);

        LearningMetricsDTO dto = new LearningMetricsDTO();
        dto.setStudentId(studentId);
        dto.setLearningVelocity(learningVelocity(sessions));
        dto.setRetentionScore(retentionScore(masteries));
        dto.setImprovementIndex(improvementIndex(behaviors));
        dto.setHintDependency(hintDependency(behaviors));
        dto.setReasoningGrowth(trend(behaviors, b -> toDouble(b.getReasoningLength())));
        dto.setConsistencyScore(consistencyScore(sessions));
        dto.setConfidenceGrowth(trend(behaviors, StudentBehavior::getConfidenceScore));
        dto.setKnowledgeGrowth(knowledgeGrowth(masteries));
        dto.setMasteryTrend(trend(behaviors, StudentBehavior::getMasteryScore));
        dto.setComputedAt(LocalDateTime.now());

        eventPublisher.publishLearningMetricUpdated(new LearningMetricUpdatedEvent(studentId, LocalDateTime.now()));

        return dto;
    }

    /** Fraction of the student's sessions that reached MASTERED. */
    private double learningVelocity(List<TutoringSession> sessions) {
        if (sessions.isEmpty()) return 0.0;
        long mastered = sessions.stream().filter(s -> s.getStatus() == TutoringSession.Status.MASTERED).count();
        return round((double) mastered / sessions.size());
    }

    /**
     * Of the concepts not practiced in FORGETTING_LOOKBACK_DAYS days, the
     * fraction still at/above the strong threshold. Optimistic default
     * (1.0) when there isn't enough stale history to say otherwise yet --
     * mirrors the "zero rather than a guess" convention used elsewhere in
     * Phase 2, just inverted since 1.0 is retention's neutral starting point.
     */
    private double retentionScore(List<StudentConceptMastery> masteries) {
        List<StudentConceptMastery> stale = masteries.stream()
                .filter(m -> m.getLastPracticed() != null
                        && ChronoUnit.DAYS.between(m.getLastPracticed(), LocalDateTime.now()) >= FORGETTING_LOOKBACK_DAYS)
                .toList();
        if (stale.isEmpty()) return 1.0;
        long retained = stale.stream().filter(m -> m.getMasteryScore() != null && m.getMasteryScore() >= STRONG_THRESHOLD).count();
        return round((double) retained / stale.size());
    }

    /** Relative change in average quiz score between the first and second half of history. */
    private double improvementIndex(List<StudentBehavior> behaviors) {
        List<Double> quizScores = behaviors.stream()
                .map(StudentBehavior::getQuizScore).filter(Objects::nonNull).toList();
        if (quizScores.size() < MIN_HISTORY_FOR_TREND) return 0.0;

        int mid = quizScores.size() / 2;
        double firstHalf = average(quizScores.subList(0, mid));
        double secondHalf = average(quizScores.subList(mid, quizScores.size()));
        if (firstHalf == 0.0) return secondHalf > 0.0 ? 1.0 : 0.0;
        return round((secondHalf - firstHalf) / firstHalf);
    }

    /**
     * How much of problem-solving leans on hints relative to independent
     * attempts: hints / (hints + attempts). 0.0 = fully independent,
     * 1.0 = fully hint-driven.
     */
    private double hintDependency(List<StudentBehavior> behaviors) {
        double avgHint = averageOrZero(behaviors, b -> toDouble(b.getHintLevel()));
        double avgAttempts = averageOrZero(behaviors, b -> toDouble(b.getAttemptCount()));
        if (avgHint + avgAttempts == 0.0) return 0.0;
        return round(clamp(avgHint / (avgHint + avgAttempts)));
    }

    /**
     * How evenly spaced study sessions are, expressed as 1 minus the
     * coefficient of variation of the gaps between consecutive sessions
     * (clamped). Needs at least 3 sessions to say anything meaningful.
     */
    private double consistencyScore(List<TutoringSession> sessions) {
        List<LocalDateTime> starts = sessions.stream()
                .map(TutoringSession::getCreatedAt).filter(Objects::nonNull).sorted().toList();
        if (starts.size() < 3) return 0.0;

        List<Long> gapsHours = new ArrayList<>();
        for (int i = 1; i < starts.size(); i++) {
            gapsHours.add(ChronoUnit.HOURS.between(starts.get(i - 1), starts.get(i)));
        }
        double meanGap = gapsHours.stream().mapToLong(Long::longValue).average().orElse(0.0);
        if (meanGap == 0.0) return 1.0; // sessions effectively back-to-back -- maximally consistent
        double variance = gapsHours.stream().mapToDouble(g -> Math.pow(g - meanGap, 2)).average().orElse(0.0);
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = stdDev / meanGap;
        return round(clamp(1.0 - Math.min(1.0, coefficientOfVariation)));
    }

    /** Fraction of attempted concepts currently at/above the strong (mastery) threshold. */
    private double knowledgeGrowth(List<StudentConceptMastery> masteries) {
        if (masteries.isEmpty()) return 0.0;
        long mastered = masteries.stream()
                .filter(m -> m.getMasteryScore() != null && m.getMasteryScore() >= STRONG_THRESHOLD).count();
        return round((double) mastered / masteries.size());
    }

    /**
     * Second-half average minus first-half average -- positive means
     * improving, negative means declining. Same convention as
     * StudentLearningProfileService's trend() so metric readers can
     * compare signs consistently across the two services.
     */
    private double trend(List<StudentBehavior> behaviors, Function<StudentBehavior, Double> extractor) {
        List<Double> values = behaviors.stream().map(extractor).filter(Objects::nonNull).toList();
        if (values.size() < MIN_HISTORY_FOR_TREND) return 0.0;
        int mid = values.size() / 2;
        double firstHalf = average(values.subList(0, mid));
        double secondHalf = average(values.subList(mid, values.size()));
        return round(secondHalf - firstHalf);
    }

    private double averageOrZero(List<StudentBehavior> behaviors, Function<StudentBehavior, Double> extractor) {
        List<Double> values = behaviors.stream().map(extractor).filter(Objects::nonNull).toList();
        return values.isEmpty() ? 0.0 : average(values);
    }

    private Double toDouble(Integer value) {
        return value != null ? value.doubleValue() : null;
    }

    private double average(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private double clamp(double v) { return Math.max(0.0, Math.min(1.0, v)); }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
