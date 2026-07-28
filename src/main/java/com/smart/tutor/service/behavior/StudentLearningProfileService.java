package com.smart.tutor.service.behavior;

import com.smart.tutor.event.BehaviorEventPublisher;
import com.smart.tutor.event.BehaviorLoggedEvent;
import com.smart.tutor.event.LearningProfileUpdatedEvent;
import com.smart.tutor.model.*;
import com.smart.tutor.repository.*;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Student Learning Profile Service (Phase 2, Module 3).
 *
 * Recomputes the student's digital twin from StudentBehavior history plus
 * the existing StudentConceptMastery / TutoringSession tables. Every
 * number here is a straightforward aggregate or heuristic over real data
 * -- nothing is a model prediction. Several fields (learningStyle here,
 * forgettingRate, motivationScore) are v1 heuristics, called out in
 * comments, because this codebase doesn't yet have every signal a more
 * sophisticated version would want (e.g. real quiz-answer submissions,
 * repeated-testing-over-time data for a proper forgetting curve).
 *
 * This is a current-state upsert, not an append-only log -- one row per
 * student, recomputed in place whenever called.
 */
@Service
public class StudentLearningProfileService {

    private static final double STRONG_THRESHOLD = 0.7;
    private static final double WEAK_THRESHOLD = 0.4;
    private static final int FORGETTING_LOOKBACK_DAYS = 14;

    private final StudentBehaviorRepository behaviorRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final TutoringSessionRepository sessionRepository;
    private final ConceptRepository conceptRepository;
    private final StudentRepository studentRepository;
    private final StudentLearningProfileRepository profileRepository;
    private final BehaviorEventPublisher eventPublisher;

    public StudentLearningProfileService(StudentBehaviorRepository behaviorRepository,
                                          StudentConceptMasteryRepository masteryRepository,
                                          TutoringSessionRepository sessionRepository,
                                          ConceptRepository conceptRepository,
                                          StudentRepository studentRepository,
                                          StudentLearningProfileRepository profileRepository,
                                          BehaviorEventPublisher eventPublisher) {
        this.behaviorRepository = behaviorRepository;
        this.masteryRepository = masteryRepository;
        this.sessionRepository = sessionRepository;
        this.conceptRepository = conceptRepository;
        this.studentRepository = studentRepository;
        this.profileRepository = profileRepository;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    @Transactional
    public void onBehaviorLogged(BehaviorLoggedEvent event) {
        // "Continuously evolve as students learn" -- recompute the digital
        // twin every time a new behavior row lands, not on a fixed schedule.
        recomputeFor(event.studentId());
    }

    @Transactional
    public StudentLearningProfile recomputeFor(Long studentId) {
        List<StudentBehavior> behaviors = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);
        List<TutoringSession> sessions = sessionRepository.findByStudentId(studentId);
        List<StudentConceptMastery> masteries = masteryRepository.findByStudentId(studentId);

        StudentLearningProfile profile = profileRepository.findByStudentId(studentId)
                .orElseGet(() -> {
                    StudentLearningProfile p = new StudentLearningProfile();
                    p.setStudentId(studentId);
                    return p;
                });

        profile.setAverageHintUsage(avg(behaviors, StudentBehavior::getHintLevel));
        profile.setAverageAttempts(avg(behaviors, StudentBehavior::getAttemptCount));
        profile.setAverageQuizScore(avgDouble(behaviors, StudentBehavior::getQuizScore));
        profile.setAverageVerificationScore(avgDouble(behaviors, StudentBehavior::getVerificationScore));

        double avgReasoningLength = avgOrZero(behaviors, StudentBehavior::getReasoningLength);
        // Heuristic v1: normalize against a 200-character reference response length.
        profile.setReasoningScore(clamp(avgReasoningLength / 200.0));

        profile.setConfidenceTrend(trend(behaviors, StudentBehavior::getConfidenceScore));
        profile.setMasteryTrend(trend(behaviors, StudentBehavior::getMasteryScore));

        long frustratedOrLosingFocus = behaviors.stream()
                .map(StudentBehavior::getBehaviorPrediction)
                .filter(label -> "FRUSTRATED".equals(label) || "LOSING_FOCUS".equals(label))
                .count();
        double negativeFraction = behaviors.isEmpty() ? 0.0 : (double) frustratedOrLosingFocus / behaviors.size();
        profile.setMotivationScore(clamp(1.0 - negativeFraction));

        long deepSignals = behaviors.stream()
                .map(StudentBehavior::getBehaviorPrediction)
                .filter(l -> "REASONING".equals(l) || "FAST_LEARNER".equals(l) || "READY_FOR_CHALLENGE".equals(l))
                .count();
        long surfaceSignals = behaviors.stream()
                .map(StudentBehavior::getBehaviorPrediction)
                .filter(l -> "MEMORIZING".equals(l) || "GUESSING".equals(l))
                .count();
        // Heuristic v1: dominant behavior-label pattern, not a validated learning-styles taxonomy.
        String learningStyle = deepSignals == surfaceSignals ? "BALANCED"
                : deepSignals > surfaceSignals ? "DEEP_LEARNER" : "SURFACE_LEARNER";
        profile.setLearningStyle(learningStyle);

        List<TutoringSession> terminalSessions = sessions.stream()
                .filter(s -> s.getStatus() != TutoringSession.Status.ACTIVE && s.getStatus() != TutoringSession.Status.VERIFYING)
                .toList();
        long masteredCount = terminalSessions.stream().filter(s -> s.getStatus() == TutoringSession.Status.MASTERED).count();
        profile.setPersistenceScore(terminalSessions.isEmpty() ? null : (double) masteredCount / terminalSessions.size());
        profile.setLearningVelocity(sessions.isEmpty() ? 0.0 : (double) masteredCount / sessions.size());

        double daysSinceFirstSession = sessions.stream()
                .map(TutoringSession::getCreatedAt)
                .min(LocalDateTime::compareTo)
                .map(first -> (double) Math.max(1, ChronoUnit.DAYS.between(first, LocalDateTime.now()) + 1))
                .orElse(1.0);
        profile.setStudyFrequency(sessions.isEmpty() ? 0.0 : sessions.size() / daysSinceFirstSession);

        // Heuristic v1: fraction of concepts not practiced in FORGETTING_LOOKBACK_DAYS days
        // that have since fallen below the "strong" threshold. Zero (rather than a guess)
        // when there isn't yet enough history for this to mean anything.
        List<StudentConceptMastery> stale = masteries.stream()
                .filter(m -> m.getLastPracticed() != null
                        && ChronoUnit.DAYS.between(m.getLastPracticed(), LocalDateTime.now()) >= FORGETTING_LOOKBACK_DAYS)
                .toList();
        double forgettingRate = stale.isEmpty() ? 0.0
                : stale.stream().filter(m -> m.getMasteryScore() < STRONG_THRESHOLD).count() / (double) stale.size();
        profile.setForgettingRate(forgettingRate);
        profile.setMemoryRetentionScore(clamp(1.0 - forgettingRate));

        profile.setStrongConcepts(masteries.stream()
                .filter(m -> m.getMasteryScore() >= STRONG_THRESHOLD)
                .map(m -> conceptRepository.findById(m.getConceptId()).map(Concept::getName).orElse("concept#" + m.getConceptId()))
                .toList());
        profile.setWeakConcepts(masteries.stream()
                .filter(m -> m.getMasteryScore() < WEAK_THRESHOLD)
                .map(m -> conceptRepository.findById(m.getConceptId()).map(Concept::getName).orElse("concept#" + m.getConceptId()))
                .toList());

        studentRepository.findById(studentId)
                .ifPresent(student -> profile.setFavoriteExampleType(student.getFavoriteExampleDomain()));

        profile.setLastUpdated(LocalDateTime.now());
        StudentLearningProfile saved = profileRepository.save(profile);

        eventPublisher.publishLearningProfileUpdated(new LearningProfileUpdatedEvent(
                studentId, saved.getLearningStyle(),
                saved.getMasteryTrend() != null ? saved.getMasteryTrend() : 0.0, LocalDateTime.now()));

        return saved;
    }

    private Double avg(List<StudentBehavior> behaviors, java.util.function.Function<StudentBehavior, Integer> extractor) {
        List<Integer> values = behaviors.stream().map(extractor).filter(java.util.Objects::nonNull).toList();
        return values.isEmpty() ? null : round(values.stream().mapToInt(Integer::intValue).average().orElse(0.0));
    }

    private Double avgDouble(List<StudentBehavior> behaviors, java.util.function.Function<StudentBehavior, Double> extractor) {
        List<Double> values = behaviors.stream().map(extractor).filter(java.util.Objects::nonNull).toList();
        return values.isEmpty() ? null : round(values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
    }

    private double avgOrZero(List<StudentBehavior> behaviors, java.util.function.Function<StudentBehavior, Integer> extractor) {
        Double v = avg(behaviors, extractor);
        return v == null ? 0.0 : v;
    }

    /** Second-half average minus first-half average -- positive means improving. */
    private Double trend(List<StudentBehavior> behaviors, java.util.function.Function<StudentBehavior, Double> extractor) {
        List<Double> values = behaviors.stream().map(extractor).filter(java.util.Objects::nonNull).toList();
        if (values.size() < 4) return 0.0; // not enough history to call it a trend yet
        int mid = values.size() / 2;
        double firstHalf = values.subList(0, mid).stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double secondHalf = values.subList(mid, values.size()).stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return round(secondHalf - firstHalf);
    }

    private double clamp(double v) { return Math.max(0.0, Math.min(1.0, v)); }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
