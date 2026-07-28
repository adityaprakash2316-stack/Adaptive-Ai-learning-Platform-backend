package com.smart.tutor.service;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.Student;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringMessage;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Phase 2, Module 4: expanded to layer StudentLearningProfile ("what the
 * system has observed") on top of the Phase 1 context ("raw facts from
 * mastery/session tables"). If no profile exists yet for a student (e.g.
 * their first-ever turn, before any StudentBehavior rows have
 * accumulated), the digital-twin fields are simply left null rather than
 * guessed at -- callers already treat nulls as "unknown" in
 * toPromptSummary().
 */
@Service
public class StudentContextService {

    private static final double STRONG_THRESHOLD = 0.7;
    private static final double WEAK_THRESHOLD = 0.4;
    private static final int MISCONCEPTION_LOOKBACK = 5;
    private static final int RECENT_BEHAVIOR_LOOKBACK = 5;

    private final StudentConceptMasteryRepository masteryRepository;
    private final TutoringSessionRepository sessionRepository;
    private final TutoringMessageRepository messageRepository;
    private final ConceptRepository conceptRepository;
    private final StudentRepository studentRepository;
    private final StreakCalculator streakCalculator;
    private final StudentLearningProfileRepository profileRepository;
    private final StudentBehaviorRepository behaviorRepository;

    public StudentContextService(StudentConceptMasteryRepository masteryRepository,
                                  TutoringSessionRepository sessionRepository,
                                  TutoringMessageRepository messageRepository,
                                  ConceptRepository conceptRepository,
                                  StudentRepository studentRepository,
                                  StreakCalculator streakCalculator,
                                  StudentLearningProfileRepository profileRepository,
                                  StudentBehaviorRepository behaviorRepository) {
        this.masteryRepository = masteryRepository;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.conceptRepository = conceptRepository;
        this.studentRepository = studentRepository;
        this.streakCalculator = streakCalculator;
        this.profileRepository = profileRepository;
        this.behaviorRepository = behaviorRepository;
    }

    public StudentMemoryContext buildContext(Long studentId, Long currentConceptId) {
        List<StudentConceptMastery> allMastery = masteryRepository.findByStudentId(studentId);

        List<String> strong = allMastery.stream()
                .filter(m -> m.getMasteryScore() >= STRONG_THRESHOLD)
                .map(m -> conceptName(m.getConceptId()))
                .toList();

        List<String> weak = allMastery.stream()
                .filter(m -> m.getMasteryScore() < WEAK_THRESHOLD)
                .map(m -> conceptName(m.getConceptId()))
                .toList();

        double currentMastery = allMastery.stream()
                .filter(m -> m.getConceptId().equals(currentConceptId))
                .map(StudentConceptMastery::getMasteryScore)
                .findFirst()
                .orElse(0.0);

        int totalAttempts = allMastery.stream().mapToInt(StudentConceptMastery::getAttempts).sum();

        List<TutoringSession> sessions = sessionRepository.findByStudentId(studentId);
        List<Long> sessionIds = sessions.stream().map(TutoringSession::getId).toList();

        List<String> misconceptions = sessionIds.isEmpty()
                ? List.of()
                : messageRepository.findRecentMisconceptions(sessionIds, PageRequest.of(0, MISCONCEPTION_LOOKBACK))
                    .stream()
                    .map(TutoringMessage::getMisconception)
                    .toList();

        Student student = studentRepository.findById(studentId).orElse(null);
        String learningStyle = student != null ? student.getLearningStyle() : null;
        String preferredLanguage = student != null ? student.getPreferredLanguage() : null;
        String favoriteExampleDomain = student != null ? student.getFavoriteExampleDomain() : null;

        double avgHintLevel = sessions.stream().mapToInt(TutoringSession::getHintLevel).average().orElse(0.0);
        double avgAttempts = sessions.stream().mapToInt(TutoringSession::getAttemptCount).average().orElse(0.0);
        int streak = streakCalculator.computeStreakDays(sessions);
        int studyTimeMinutes = sessions.stream()
                .mapToInt(s -> (int) java.time.temporal.ChronoUnit.MINUTES.between(s.getCreatedAt(), s.getUpdatedAt()))
                .sum();

        StudentMemoryContext context = new StudentMemoryContext();
        context.setStudentId(studentId);
        context.setStrongConcepts(strong);
        context.setWeakConcepts(weak);
        context.setRecentMisconceptions(misconceptions);
        context.setCurrentConceptMastery(currentMastery);
        context.setTotalPastAttempts(totalAttempts);
        context.setTotalSessions(sessionIds.size());
        context.setLearningStyle(learningStyle);
        context.setPreferredLanguage(preferredLanguage);
        context.setFavoriteExampleDomain(favoriteExampleDomain);
        context.setAverageHintLevel(Math.round(avgHintLevel * 10.0) / 10.0);
        context.setAverageAttemptsPerSession(Math.round(avgAttempts * 10.0) / 10.0);
        context.setDailyStreak(streak);
        context.setTotalStudyTimeMinutes(studyTimeMinutes);

        profileRepository.findByStudentId(studentId).ifPresent(profile -> applyProfile(context, profile, streak));

        return context;
    }

    /** Module 4: layer the digital twin's observed fields onto the raw context. */
    private void applyProfile(StudentMemoryContext context, StudentLearningProfile profile, int streak) {
        context.setObservedLearningStyle(profile.getLearningStyle());
        context.setAverageQuizScore(profile.getAverageQuizScore());
        context.setAverageVerificationScore(profile.getAverageVerificationScore());
        context.setReasoningScore(profile.getReasoningScore());
        context.setConfidenceTrend(profile.getConfidenceTrend());
        context.setMasteryTrend(profile.getMasteryTrend());
        context.setLearningVelocity(profile.getLearningVelocity());
        context.setMemoryRetentionScore(profile.getMemoryRetentionScore());
        context.setMotivationScore(profile.getMotivationScore());
        context.setPersistenceScore(profile.getPersistenceScore());

        List<String> successes = behaviorRepository.findByStudentIdOrderByTimestampAsc(context.getStudentId()).stream()
                .filter(b -> "REASONING".equals(b.getBehaviorPrediction())
                        || "FAST_LEARNER".equals(b.getBehaviorPrediction())
                        || "MOTIVATED".equals(b.getBehaviorPrediction()))
                .map(StudentBehavior::getBehaviorPrediction)
                .toList();
        int from = Math.max(0, successes.size() - RECENT_BEHAVIOR_LOOKBACK);
        context.setRecentSuccesses(successes.subList(from, successes.size()));

        Double frequency = profile.getStudyFrequency();
        String pattern = frequency != null
                ? String.format("~%.1f sessions/day, current streak %d day(s)", frequency, streak)
                : "not enough history yet";
        context.setStudyPatternSummary(pattern);
    }

    private String conceptName(Long conceptId) {
        return conceptRepository.findById(conceptId).map(Concept::getName).orElse("concept#" + conceptId);
    }
}
