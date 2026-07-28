package com.smart.tutor.service.behavior;

import com.smart.tutor.event.*;
import com.smart.tutor.model.*;
import com.smart.tutor.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Behavior Logger (Phase 2, Module 2).
 *
 * The single place that turns a Phase 1 event (or, for the two
 * interaction types with no natural event yet -- feedback and every
 * learning-path check, not just the ones that change the path -- a
 * direct call from the calling service) into one persisted
 * StudentBehavior row.
 *
 * Rich, rule-based labeling (BehaviorAnalyzer) only runs for HINT and
 * VERIFICATION rows, where hint level / attempt count / confidence /
 * reasoning length give it enough signal to say something meaningful.
 * QUIZ / REPORT / FEEDBACK / LEARNING_PATH / MASTERY_UPDATE rows are
 * still logged for the dataset, but behaviorPrediction is left null for
 * those rather than forcing a label onto too little context.
 */
@Component
public class BehaviorLogger {

    private static final Logger log = LoggerFactory.getLogger(BehaviorLogger.class);

    private final TutoringMessageRepository messageRepository;
    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final StudentLearningProfileRepository profileRepository;
    private final StudentRepository studentRepository;
    private final BehaviorAnalyzer behaviorAnalyzer;
    private final BehaviorService behaviorService;
    private final BehaviorEventPublisher eventPublisher;

    public BehaviorLogger(TutoringMessageRepository messageRepository,
                           ConceptRepository conceptRepository,
                           StudentConceptMasteryRepository masteryRepository,
                           StudentLearningProfileRepository profileRepository,
                           StudentRepository studentRepository,
                           BehaviorAnalyzer behaviorAnalyzer,
                           BehaviorService behaviorService,
                           BehaviorEventPublisher eventPublisher) {
        this.messageRepository = messageRepository;
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
        this.profileRepository = profileRepository;
        this.studentRepository = studentRepository;
        this.behaviorAnalyzer = behaviorAnalyzer;
        this.behaviorService = behaviorService;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    @Transactional
    public void onTurnCompleted(TurnCompletedEvent event) {
        log.info("===== TurnCompletedEvent received =====");

        boolean isVerificationTurn = "NOT_APPLICABLE".equals(event.classifiedIntent());
        String source = isVerificationTurn ? "VERIFICATION" : "HINT";

        StudentBehavior behavior = base(event.studentId(), event.sessionId(), event.conceptId(), source, event.occurredAt());
        behavior.setAttemptCount(event.attemptCount());
        behavior.setHintLevel(event.hintLevel());
        behavior.setConfidenceScore(event.aiConfidence());
        behavior.setDecisionTaken(event.sessionStatus());
        behavior.setVerificationScore(isVerificationTurn ? event.aiConfidence() : null);
        behavior.setShortcutProbability(isVerificationTurn ? null : shortcutProbability(event));
        behavior.setTransferQuestionScore(isVerificationTurn && event.verificationRound() == 1 ? event.aiConfidence() : null);

        List<TutoringMessage> history = messageRepository.findBySessionIdOrderByTimestampAsc(event.sessionId());
        applyMessageDerivedFields(behavior, history);

        log.info("Calling runAnalyzerAndRecord()");
        runAnalyzerAndRecord(behavior);

    }

    @EventListener
    @Transactional
    public void onMasteryAchieved(MasteryAchievedEvent event) {
        StudentBehavior behavior = base(event.studentId(), event.sessionId(), event.conceptId(), "MASTERY_UPDATE", event.occurredAt());
        behavior.setMasteryScore(event.masteryScore());
        behavior.setDecisionTaken("MASTERED");
        record(behavior); // no analyzer run -- mastery-update rows carry no fresh hint/attempt signal
    }

    @EventListener
    @Transactional
    public void onQuizCompleted(QuizCompletedEvent event) {
        StudentBehavior behavior = base(event.studentId(), null, event.conceptId(), "QUIZ", event.occurredAt());
        behavior.setDecisionTaken(event.quizType());
        // quizScore intentionally left null -- there is no answer-submission
        // workflow yet to compute a real score from (see StudentBehavior javadoc).
        record(behavior);
    }

    @EventListener
    @Transactional
    public void onReportGenerated(ReportGeneratedEvent event) {
        StudentBehavior behavior = base(event.studentId(), null, null, "REPORT", event.occurredAt());
        behavior.setMasteryScore(event.overallMasteryPercent() / 100.0);
        behavior.setDecisionTaken(event.periodType());
        record(behavior);
    }

    /** Called directly by FeedbackService -- no dedicated event exists for this interaction yet. */
    @Transactional
    public void logFeedback(Long studentId, Long sessionId, Long conceptId, Double agentConfidence, String recommendation) {
        StudentBehavior behavior = base(studentId, sessionId, conceptId, "FEEDBACK", LocalDateTime.now());
        behavior.setConfidenceScore(agentConfidence);
        behavior.setNextRecommendation(recommendation);
        behavior.setDecisionTaken("FEEDBACK_GENERATED");
        record(behavior);
    }

    /**
     * Called directly by LearningPathService for every recommendation check --
     * LearningPathChangedEvent only fires when the path actually changes, but
     * every check is still a loggable interaction for the dataset.
     */
    @Transactional
    public void logLearningPathDecision(Long studentId, Long conceptId, Double agentConfidence,
                                         String decision, String recommendation) {
        StudentBehavior behavior = base(studentId, null, conceptId, "LEARNING_PATH", LocalDateTime.now());
        behavior.setConfidenceScore(agentConfidence);
        behavior.setDecisionTaken(decision);
        behavior.setNextRecommendation(recommendation);
        record(behavior);
    }

    private StudentBehavior base(Long studentId, Long sessionId, Long conceptId, String source, LocalDateTime timestamp) {
        StudentBehavior behavior = new StudentBehavior();
        behavior.setStudentId(studentId);
        behavior.setSessionId(sessionId);
        behavior.setConceptId(conceptId);
        behavior.setSource(source);
        behavior.setTimestamp(timestamp != null ? timestamp : LocalDateTime.now());

        if (conceptId != null) {
            conceptRepository.findById(conceptId).ifPresent(c -> behavior.setDifficultyLevel(c.getDifficulty()));
            masteryRepository.findByStudentIdAndConceptId(studentId, conceptId)
                    .ifPresent(m -> behavior.setMasteryScore(m.getMasteryScore()));
        }
        behavior.setLearningStyle(resolveLearningStyle(studentId));
        return behavior;
    }

    private String resolveLearningStyle(Long studentId) {
        return profileRepository.findByStudentId(studentId)
                .map(StudentLearningProfile::getLearningStyle)
                .or(() -> studentRepository.findById(studentId).map(Student::getLearningStyle))
                .orElse(null);
    }

    private Double shortcutProbability(TurnCompletedEvent event) {
        if (event.cheatingFlagged()) return 1.0;
        if ("SHORTCUT_SEEKING".equals(event.classifiedIntent())) return 0.8;
        return 0.0;
    }

    /** Derives reasoningLength, misconceptionDetected, and responseTime from the message history. */
    private void applyMessageDerivedFields(StudentBehavior behavior, List<TutoringMessage> history) {
        if (history.isEmpty()) return;

        TutoringMessage lastAi = null;
        TutoringMessage lastStudent = null;
        for (int i = history.size() - 1; i >= 0 && (lastAi == null || lastStudent == null); i--) {
            TutoringMessage m = history.get(i);
            if (lastAi == null && m.getRole() == TutoringMessage.Role.AI) {
                lastAi = m;
            } else if (lastStudent == null && m.getRole() == TutoringMessage.Role.STUDENT) {
                lastStudent = m;
            }
        }

        if (lastAi != null) {
            behavior.setReasoningLength(lastAi.getMessage() != null ? lastAi.getMessage().length() : null);
            behavior.setMisconceptionDetected(lastAi.getMisconception());
        }

        TutoringMessage lastStudentFinal = lastStudent;
        Optional<TutoringMessage> aiBeforeStudent = lastStudent == null ? Optional.empty()
                : history.stream()
                    .filter(m -> m.getRole() == TutoringMessage.Role.AI && m.getTimestamp().isBefore(lastStudentFinal.getTimestamp()))
                    .reduce((a, b) -> b);
        if (lastStudent != null && aiBeforeStudent.isPresent()) {
            long seconds = ChronoUnit.SECONDS.between(aiBeforeStudent.get().getTimestamp(), lastStudent.getTimestamp());
            if (seconds >= 0) {
                behavior.setResponseTime(seconds * 1000L);
                behavior.setTimeSpentSeconds((int) Math.min(Integer.MAX_VALUE, seconds));
            }
        }
    }

    private void runAnalyzerAndRecord(StudentBehavior behavior) {
        log.info("BehaviorAnalyzer starting...");

        BehaviorFeatures features = new BehaviorFeatures(
                behavior.getAttemptCount(), behavior.getHintLevel(), behavior.getConfidenceScore(),
                behavior.getReasoningLength(), behavior.getShortcutProbability(), behavior.getTimeSpentSeconds(),
                behavior.getMasteryScore(), behavior.getVerificationScore());

        var prediction = behaviorAnalyzer.predict(features);
        log.info("Behavior prediction completed: {}", prediction.getLabel());

        behavior.setBehaviorPrediction(prediction.getLabel().name());
        behavior.setNextRecommendation(prediction.getRecommendedAction());

        eventPublisher.publishBehaviorPredicted(new BehaviorPredictedEvent(
                behavior.getStudentId(), behavior.getSessionId(), prediction.getLabel().name(),
                prediction.getConfidence(), prediction.getRecommendedAction(), LocalDateTime.now()));

        log.info("Recording StudentBehavior...");
        record(behavior);
    }

    private void record(StudentBehavior behavior) {
        behaviorService.record(behavior).ifPresent(saved ->
                eventPublisher.publishBehaviorLogged(new BehaviorLoggedEvent(
                        saved.getId(), saved.getStudentId(), saved.getSessionId(), saved.getConceptId(),
                        saved.getSource(), saved.getBehaviorPrediction(), LocalDateTime.now())));
    }
}