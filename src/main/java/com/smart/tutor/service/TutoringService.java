package com.smart.tutor.service;

import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.diagnosis.dto.LearningDiagnosisDTO;
import com.smart.tutor.dto.AiTutorResponse;
import com.smart.tutor.dto.CheatingSignal;
import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.dto.TutoringSessionSummary;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.dto.ValidationResult;
import com.smart.tutor.event.MasteryAchievedEvent;
import com.smart.tutor.event.TurnCompletedEvent;
import com.smart.tutor.event.TutoringEventPublisher;
import com.smart.tutor.memory.StudentMemoryService;
import com.smart.tutor.memory.model.MemoryEventType;
import com.smart.tutor.model.*;
import com.smart.tutor.orchestration.TutorPlanService;
import com.smart.tutor.orchestration.dto.TutorPlanResponse;
import com.smart.tutor.prediction.PredictionResponse;
import com.smart.tutor.prediction.PredictionService;
import com.smart.tutor.repository.*;
import com.smart.tutor.service.agent.HintAgentInput;
import com.smart.tutor.service.agent.HintGeneratorAgent;
import com.smart.tutor.service.agent.VerificationAgent;
import com.smart.tutor.service.agent.VerificationAgentInput;
import com.smart.tutor.service.decision.DecisionEngine;
import com.smart.tutor.service.feature.FeatureExtractorService;
import com.smart.tutor.service.feature.FeatureVector;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import com.smart.tutor.strategy.dto.StrategyDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Controller -> TutoringService -> AgentOrchestrator -> agents, and
 * Controller -> TutoringService -> DecisionEngine -> state transitions.
 *
 * TutoringService itself no longer decides *what* happens next (that's
 * DecisionEngine) or calls agents directly (that's AgentOrchestrator). Its
 * job is orchestrating the turn end-to-end: gather context, ask
 * DecisionEngine + AgentOrchestrator what should happen, persist the
 * result, publish events. This mirrors the original behavior exactly --
 * hint levels, verification rounds, cheating handling, and mastery
 * updates are unchanged -- just relocated into single-responsibility
 * collaborators per the Phase 1 architecture.
 */
@Service
public class TutoringService {

    private static final Logger log = LoggerFactory.getLogger(TutoringService.class);

    private final TutoringSessionRepository sessionRepository;
    private final TutoringMessageRepository messageRepository;
    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;

    private final MessageClassifierService classifierService;
    private final StudentContextService studentContextService;
    private final HintGeneratorAgent hintGeneratorAgent;
    private final VerificationAgent verificationAgent;
    private final AiResponseValidator aiResponseValidator;
    private final CheatingDetectorService cheatingDetectorService;
    private final MasteryUpdatePolicy masteryUpdatePolicy;
    private final TutoringEventPublisher eventPublisher;
    private final DecisionEngine decisionEngine;
    private final AgentOrchestrator agentOrchestrator;
    private final TutorPlanService tutorPlanService;
    private final StudentMemoryService memoryService;
    private final DecisionContextService decisionContextService;
    private final FeatureExtractorService featureExtractorService;
    private final PredictionService predictionService;
    private final StudentBehaviorRepository studentBehaviorRepository;
    private final ImageLookupService imageLookupService;


    public TutoringService(TutoringSessionRepository sessionRepository,
                            TutoringMessageRepository messageRepository,
                            ConceptRepository conceptRepository,
                            StudentConceptMasteryRepository masteryRepository,
                            MessageClassifierService classifierService,
                            StudentContextService studentContextService,
                            HintGeneratorAgent hintGeneratorAgent,
                            VerificationAgent verificationAgent,
                            AiResponseValidator aiResponseValidator,
                            CheatingDetectorService cheatingDetectorService,
                            MasteryUpdatePolicy masteryUpdatePolicy,
                            TutoringEventPublisher eventPublisher,
                            DecisionEngine decisionEngine,
                            AgentOrchestrator agentOrchestrator,
                            TutorPlanService tutorPlanService,
                            StudentMemoryService memoryService,
                            DecisionContextService decisionContextService,
                            FeatureExtractorService featureExtractorService,
                            PredictionService predictionService,
                            StudentBehaviorRepository studentBehaviorRepository,
                            ImageLookupService imageLookupService) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
        this.classifierService = classifierService;
        this.studentContextService = studentContextService;
        this.hintGeneratorAgent = hintGeneratorAgent;
        this.verificationAgent = verificationAgent;
        this.aiResponseValidator = aiResponseValidator;
        this.cheatingDetectorService = cheatingDetectorService;
        this.masteryUpdatePolicy = masteryUpdatePolicy;
        this.eventPublisher = eventPublisher;
        this.decisionEngine = decisionEngine;
        this.agentOrchestrator = agentOrchestrator;
        this.tutorPlanService = tutorPlanService;
        this.memoryService = memoryService;
        this.decisionContextService = decisionContextService;
        this.featureExtractorService = featureExtractorService;
        this.predictionService = predictionService;
        this.studentBehaviorRepository = studentBehaviorRepository;
        this.imageLookupService = imageLookupService;
    }

    @Transactional
    public TutoringTurnResponse startSession(Long studentId, Long conceptId) {
        Concept concept = conceptRepository.findById(conceptId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown concept: " + conceptId));

        // "Should redirect prerequisite?" -- DecisionEngine's call, not TutoringService's.
        Concept effectiveConcept = decisionEngine.decideStartingConcept(studentId, concept);

        TutoringSession session = new TutoringSession();
        session.setStudentId(studentId);
        session.setConceptId(effectiveConcept.getId());
        session.setStatus(TutoringSession.Status.ACTIVE);
        session.setHintLevel(0);
        session.setAttemptCount(0);
        session.setVerificationRound(0);
        sessionRepository.save(session);

        // Was a fixed template with no LLM call and no memory lookup at all
        // ("Let's think about X. What do you already know..."). Now routes
        // through the same HintGeneratorAgent every other turn uses, with
        // the same StudentMemoryContext buildHintPrompt already injects
        // into ongoing turns -- see PromptBuilderService#buildOpenerPrompt's
        // javadoc for why this is the fix for memory only ever being used
        // silently instead of being proactively surfaced to the student.
        StudentMemoryContext openerMemory = studentContextService.buildContext(studentId, effectiveConcept.getId());
        AiTutorResponse openerResponse = hintGeneratorAgent.generateOpener(effectiveConcept, openerMemory);
        String openingQuestion = openerResponse.getHint();
        ImageLookupService.ImageResult openerImage = attachVisualAid(openerResponse.getImageQuery());

        saveMessage(session.getId(), TutoringMessage.Role.AI, openingQuestion, TutoringMessage.Intent.NOT_APPLICABLE, openerImage);

        memoryService.record(studentId, session.getId(), effectiveConcept.getId(),
                MemoryEventType.TOPIC_TAUGHT, "Started session on " + effectiveConcept.getName());

        ensureDecisionContextBuilt(studentId, session.getId());

        TutoringTurnResponse response = toResponse(session, openingQuestion, TutoringMessage.Intent.NOT_APPLICABLE, null, null);
        applyImage(response, openerImage);
        return response;
    }

    /**
     * Every session this student has ever had, newest activity first -- the
     * "previous conversations" list. Every turn was already being persisted
     * to TutoringMessage via {@link #saveMessage}/{@link #saveAiMessage};
     * this just reads it back and joins in the concept name so the
     * frontend doesn't need a second round trip per row.
     *
     * NOTE: relies on {@code sessionRepository.findByStudentId(Long)}. If
     * that derived-query method doesn't already exist on
     * TutoringSessionRepository, add it -- it's a standard Spring Data
     * derived query, no custom implementation needed:
     * {@code List<TutoringSession> findByStudentId(Long studentId);}
     */
    @Transactional(readOnly = true)
    public List<TutoringSessionSummary> listSessionsForStudent(Long studentId) {
        List<TutoringSession> sessions = sessionRepository.findByStudentId(studentId);

        return sessions.stream()
                .map(session -> {
                    List<TutoringMessage> history = messageRepository
                            .findBySessionIdOrderByTimestampAsc(session.getId());
                    TutoringMessage last = history.isEmpty() ? null : history.get(history.size() - 1);

                    String conceptName = conceptRepository.findById(session.getConceptId())
                            .map(Concept::getName)
                            .orElse("Unknown topic");

                    return new TutoringSessionSummary(
                            session.getId(),
                            session.getConceptId(),
                            conceptName,
                            session.getStatus().name(),
                            last != null ? last.getMessage() : null,
                            history.size(),
                            last != null ? last.getTimestamp() : session.getUpdatedAt());
                })
                .sorted(Comparator.comparing(TutoringSessionSummary::getUpdatedAt).reversed())
                .toList();
    }

    /**
     * Full transcript for one session, oldest first -- what the frontend
     * hydrates into the chat window when a student clicks "resume" on a
     * previous conversation instead of starting a new session.
     */
    @Transactional(readOnly = true)
    public List<TutoringMessage> getSessionMessages(Long sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new IllegalArgumentException("Unknown tutoring session: " + sessionId);
        }
        return messageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
    }

    /**
     * Best-effort trigger for the Chapter 9A decision-making pipeline: if no
     * DecisionContext has been built yet for this student in this process
     * (the common case per {@code TutorPlanService#buildPlan}'s own javadoc),
     * attempt to build one from the student's most recent behavior row so
     * {@code buildTutorPlanContext} below has something to read on this and
     * later turns instead of silently staying empty forever.
     *
     * Deliberately called once per session (not once per turn) to avoid
     * hammering the ml-engine on every message, and deliberately swallows
     * every failure -- no StudentBehavior yet for this student, the
     * prediction call failing, ml-engine being unreachable, whatever -- since
     * this is a defensive enhancement, not a required step; a session must
     * always be able to start exactly as it could before this existed.
     */
    private void ensureDecisionContextBuilt(Long studentId, Long sessionId) {
        if (decisionContextService.latestContextForStudent(studentId).isPresent()) {
            return;
        }
        try {
            studentBehaviorRepository.findFirstByStudentIdOrderByTimestampDesc(studentId)
                    .ifPresent(behavior -> {
                        FeatureVector featureVector = featureExtractorService.extract(behavior);
                        PredictionResponse prediction = predictionService.predict(featureVector, sessionId, null);
                        decisionContextService.buildAndValidate(studentId, sessionId, prediction);
                    });
        } catch (RuntimeException ex) {
            log.warn("Could not build a DecisionContext for student {} at session start: {}",
                    studentId, ex.getMessage());
        }
    }

    @Transactional
    public TutoringTurnResponse handleStudentTurn(Long sessionId, String studentMessage) {
        TutoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown session: " + sessionId));
        Concept concept = conceptRepository.findById(session.getConceptId())
                .orElseThrow(() -> new IllegalStateException("Concept missing for session " + sessionId));

        int priorShortcutAttempts = countPriorShortcutAttempts(sessionId);
        TutoringMessage.Intent intent = classifierService.classify(studentMessage, priorShortcutAttempts);
        saveMessage(sessionId, TutoringMessage.Role.STUDENT, studentMessage, intent);

        if (session.getStatus() == TutoringSession.Status.ACTIVE) {
            return handleActiveTurn(session, concept, studentMessage, intent);
        } else if (session.getStatus() == TutoringSession.Status.VERIFYING) {
            return handleVerifyingTurn(session, concept, studentMessage);
        } else {
            // session already reached a terminal state
            String msg = "This session already concluded with status " + session.getStatus()
                    + ". Start a new session to continue practicing.";
            return toResponse(session, msg, intent, null, null);
        }
    }

    private TutoringTurnResponse handleActiveTurn(TutoringSession session, Concept concept,
                                                    String studentMessage, TutoringMessage.Intent intent) {
        boolean isShortcut = intent == TutoringMessage.Intent.SHORTCUT_SEEKING;

        List<TutoringMessage> history = messageRepository.findBySessionIdOrderByTimestampAsc(session.getId());
        CheatingSignal cheatingSignal = cheatingDetectorService.analyze(history, studentMessage, session.getHintLevel());

        StudentMemoryContext memory = studentContextService.buildContext(session.getStudentId(), concept.getId());
        boolean forceExtraReasoning = isShortcut || cheatingSignal.isSuspicious();
        String tutorPlanContext = buildTutorPlanContext(session.getStudentId());

        HintAgentInput input = new HintAgentInput(concept, session, memory, studentMessage, forceExtraReasoning, tutorPlanContext);
        AgentExecutionContext ctx = AgentExecutionContext.of(session.getStudentId(), session.getId(), concept.getId());

        AiTutorResponse aiResponse = agentOrchestrator.execute(
                "HintGeneratorAgent", hintGeneratorAgent, input, ctx,
                r -> "Hint level " + session.getHintLevel() + " -> proposed nextState " + r.getNextState(),
                this::safeFallbackHint);

        ValidationResult validation = aiResponseValidator.validate(aiResponse, session.getStatus());
        if (!validation.isValid()) {
            // Never trust a malformed AI response -- fall back to a safe guiding
            // question and keep the session exactly where it was.
            aiResponse = safeFallbackHint();
        }

        // --- DecisionEngine owns the state transition; the LLM only proposes ---
        DecisionEngine.ActiveTurnDecision decision =
                decisionEngine.decideActiveTurnOutcome(session, aiResponse, forceExtraReasoning);

        session.setAttemptCount(decision.nextAttemptCount());
        session.setHintLevel(decision.nextHintLevel());
        if (decision.moveToVerifying()) {
            session.setStatus(TutoringSession.Status.VERIFYING);
            session.setVerificationRound(0);
        }
        // otherwise stay ACTIVE regardless of what the model proposed

        session.setUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

        ImageLookupService.ImageResult image = attachVisualAid(aiResponse.getImageQuery());
        saveAiMessage(session.getId(), aiResponse, image);
        recordMistakeIfAny(session, aiResponse.getMisconception());

        TutoringTurnResponse response = toResponse(session, aiResponse.getHint(), intent,
                aiResponse.getMisconception(), aiResponse.getConfidence());
        response.setCheatingFlagged(cheatingSignal.isSuspicious());
        response.setCheatingReasons(cheatingSignal.getReasons());
        applyImage(response, image);

        eventPublisher.publishTurnCompleted(new TurnCompletedEvent(
                session.getId(), session.getStudentId(), session.getConceptId(),
                session.getStatus().name(), session.getHintLevel(), session.getAttemptCount(),
                session.getVerificationRound(), intent.name(), aiResponse.getConfidence(),
                cheatingSignal.isSuspicious(), LocalDateTime.now()));

        return response;
    }

    private TutoringTurnResponse handleVerifyingTurn(TutoringSession session, Concept concept, String studentAnswer) {
        StudentMemoryContext memory = studentContextService.buildContext(session.getStudentId(), concept.getId());
        String tutorPlanContext = buildTutorPlanContext(session.getStudentId());
        VerificationAgentInput input = new VerificationAgentInput(concept, session, memory, studentAnswer, tutorPlanContext);
        AgentExecutionContext ctx = AgentExecutionContext.of(session.getStudentId(), session.getId(), concept.getId());

        AiTutorResponse aiResponse = agentOrchestrator.execute(
                "VerificationAgent", verificationAgent, input, ctx,
                r -> "Verification round " + session.getVerificationRound() + " -> proposed nextState " + r.getNextState(),
                this::safeFallbackVerification);

        ValidationResult validation = aiResponseValidator.validate(aiResponse, session.getStatus());
        if (!validation.isValid()) {
            aiResponse = safeFallbackVerification();
        }

        // Confidence gate (already enforced once by AgentOrchestrator on the raw
        // agent output) is re-checked here against the *validated* response,
        // since AiResponseValidator may have replaced it with the fallback.
        boolean confidentEnough = aiResponseValidator.isConfidentEnough(aiResponse);

        DecisionEngine.VerifyingTurnDecision decision =
                decisionEngine.decideVerifyingTurnOutcome(session, aiResponse, confidentEnough);

        if (decision.isTerminal()) {
            session.setStatus(decision.terminalStatus());
            boolean succeeded = decision.terminalStatus() == TutoringSession.Status.MASTERED;
            updateMastery(session.getStudentId(), session.getConceptId(), succeeded);
            if (succeeded) {
                double masteryScore = masteryRepository
                        .findByStudentIdAndConceptId(session.getStudentId(), session.getConceptId())
                        .map(StudentConceptMastery::getMasteryScore).orElse(1.0);
                eventPublisher.publishMasteryAchieved(new MasteryAchievedEvent(
                        session.getStudentId(), session.getConceptId(), session.getId(), masteryScore, LocalDateTime.now()));
                recordMasteryMemory(session, concept, masteryScore);
            } else {
                recordWeakAreaMemory(session, concept, decision.terminalStatus());
            }
        } else {
            session.setVerificationRound(decision.nextVerificationRound());
        }

        session.setUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

        ImageLookupService.ImageResult image = attachVisualAid(aiResponse.getImageQuery());
        saveAiMessage(session.getId(), aiResponse, image);
        recordMistakeIfAny(session, aiResponse.getMisconception());

        eventPublisher.publishTurnCompleted(new TurnCompletedEvent(
                session.getId(), session.getStudentId(), session.getConceptId(),
                session.getStatus().name(), session.getHintLevel(), session.getAttemptCount(),
                session.getVerificationRound(), TutoringMessage.Intent.NOT_APPLICABLE.name(),
                aiResponse.getConfidence(), false, LocalDateTime.now()));

        TutoringTurnResponse response = toResponse(session, aiResponse.getHint(), TutoringMessage.Intent.NOT_APPLICABLE,
                aiResponse.getMisconception(), aiResponse.getConfidence());
        applyImage(response, image);
        return response;
    }

    /**
     * Structured Reasoning/Diagnosis/Strategy/Planning summary for this student, formatted for
     * appending to an agent's prompt -- the "backend as brain, LLM gets structured context instead
     * of just the raw message" integration. Returns null (not an empty string) whenever there is
     * nothing to add, so callers can cheaply skip appending anything:
     *
     * <ul>
     *   <li>no DecisionContext has been built for this student yet -- {@link
     *       #ensureDecisionContextBuilt} attempts this once per session at {@link #startSession},
     *       but is itself best-effort (no StudentBehavior row yet, prediction call failed, etc.),
     *       so this can still legitimately be empty, or</li>
     *   <li>the pipeline throws for any reason.</li>
     * </ul>
     *
     * Deliberately swallows and logs rather than propagating -- a problem in the newer
     * reasoning/diagnosis/strategy/planning pipeline must never break a student's live tutoring
     * turn, which worked fine before this integration existed.
     */
    private String buildTutorPlanContext(Long studentId) {
        try {
            Optional<TutorPlanResponse> plan = tutorPlanService.buildPlan(studentId);
            if (plan.isEmpty()) {
                return null;
            }

            LearningDiagnosisDTO diagnosis = plan.get().getDiagnosis();
            StrategyDTO strategy = plan.get().getStrategy();

            StringBuilder context = new StringBuilder("Additional context from the reasoning/diagnosis/strategy pipeline:\n");
            if (diagnosis != null) {
                context.append("- Student level / knowledge readiness: ").append(diagnosis.getKnowledgeReadiness()).append('\n');
                context.append("- Learning style: ").append(diagnosis.getLearningStyle()).append('\n');
                context.append("- Learning foundation: ").append(diagnosis.getLearningFoundation()).append('\n');
            }
            if (strategy != null) {
                context.append("- Recommended teaching strategy: ").append(strategy.getSelectedStrategy())
                        .append(" (").append(strategy.getSelectionReason()).append(")\n");
            }
            context.append("Use this to tailor your explanation style and depth, but always respond to the ")
                    .append("student's actual message below.");
            return context.toString();
        } catch (RuntimeException ex) {
            log.warn("Could not build tutor plan context for student {}: {}", studentId, ex.getMessage());
            return null;
        }
    }

    private AiTutorResponse safeFallbackHint() {
        AiTutorResponse fallback = new AiTutorResponse();
        fallback.setHint("Let's take another look -- can you walk me through your thinking so far?");
        fallback.setNextState("ACTIVE");
        fallback.setConfidence(0.0);
        fallback.setReasoning("Fallback: AI hint rejected for low confidence or malformed response.");
        return fallback;
    }

    private AiTutorResponse safeFallbackVerification() {
        AiTutorResponse fallback = new AiTutorResponse();
        fallback.setHint("Can you explain, in your own words, why that answer works?");
        fallback.setNextState("VERIFYING");
        fallback.setConfidence(0.0);
        fallback.setReasoning("Fallback: AI verification rejected for low confidence or malformed response.");
        return fallback;
    }

    private void updateMastery(Long studentId, Long conceptId, boolean succeeded) {
        StudentConceptMastery mastery = masteryRepository
                .findByStudentIdAndConceptId(studentId, conceptId)
                .orElseGet(() -> {
                    StudentConceptMastery m = new StudentConceptMastery();
                    m.setStudentId(studentId);
                    m.setConceptId(conceptId);
                    return m;
                });

        mastery.setAttempts(mastery.getAttempts() + 1);
        double updated = masteryUpdatePolicy.nextScore(mastery.getMasteryScore(), succeeded);
        mastery.setMasteryScore(updated);
        mastery.setLastPracticed(LocalDateTime.now());
        masteryRepository.save(mastery);
    }

    /** Records a MISTAKE_MADE memory entry whenever the agent flagged a misconception on this
     * turn -- wires the memory stream up to a signal that already existed (persisted on the AI
     * message via {@link #saveAiMessage}) but nothing durable/cross-session read from before. */
    private void recordMistakeIfAny(TutoringSession session, String misconception) {
        if (misconception == null || misconception.isBlank()) {
            return;
        }
        memoryService.record(session.getStudentId(), session.getId(), session.getConceptId(),
                MemoryEventType.MISTAKE_MADE, misconception);
    }

    /** MASTERED always records an ACHIEVEMENT. Mastering without needing any hints and on the
     * first attempt additionally records STRONG_AREA_IDENTIFIED -- a simple, explainable
     * heuristic over data this class already tracks (hintLevel/attemptCount), not a new scoring
     * model. */
    private void recordMasteryMemory(TutoringSession session, Concept concept, double masteryScore) {
        memoryService.record(session.getStudentId(), session.getId(), session.getConceptId(),
                MemoryEventType.ACHIEVEMENT,
                "Mastered " + concept.getName() + " (score " + String.format("%.2f", masteryScore) + ")");

        if (session.getHintLevel() == 0 && session.getAttemptCount() <= 1) {
            memoryService.record(session.getStudentId(), session.getId(), session.getConceptId(),
                    MemoryEventType.STRONG_AREA_IDENTIFIED,
                    concept.getName() + " -- mastered with no hints needed");
        }
    }

    /** SURFACE_ONLY/STILL_CONFUSED both mean verification did not confirm real understanding --
     * recorded as WEAK_AREA_IDENTIFIED so resumeContext (StudentMemoryService) can surface it on
     * the student's next session. */
    private void recordWeakAreaMemory(TutoringSession session, Concept concept,
                                       TutoringSession.Status terminalStatus) {
        memoryService.record(session.getStudentId(), session.getId(), session.getConceptId(),
                MemoryEventType.WEAK_AREA_IDENTIFIED,
                concept.getName() + " -- verification ended as " + terminalStatus.name());
    }

    private int countPriorShortcutAttempts(Long sessionId) {
        List<TutoringMessage> history = messageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        return (int) history.stream()
                .filter(m -> m.getRole() == TutoringMessage.Role.STUDENT)
                .filter(m -> m.getIntent() == TutoringMessage.Intent.SHORTCUT_SEEKING)
                .count();
    }

    private void saveMessage(Long sessionId, TutoringMessage.Role role, String text, TutoringMessage.Intent intent) {
        saveMessage(sessionId, role, text, intent, null);
    }

    private void saveMessage(Long sessionId, TutoringMessage.Role role, String text, TutoringMessage.Intent intent,
                              ImageLookupService.ImageResult image) {
        TutoringMessage msg = new TutoringMessage();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setMessage(text);
        msg.setIntent(intent);
        if (image != null) {
            msg.setImageUrl(image.imageUrl());
            msg.setImageAlt(image.alt());
            msg.setImageAttributionUrl(image.attributionUrl());
        }
        messageRepository.save(msg);
    }

    // AI messages also persist any detected misconception, feeding long-term
    // student memory (StudentContextService) for future sessions.
    private void saveAiMessage(Long sessionId, AiTutorResponse aiResponse, ImageLookupService.ImageResult image) {
        TutoringMessage msg = new TutoringMessage();
        msg.setSessionId(sessionId);
        msg.setRole(TutoringMessage.Role.AI);
        msg.setMessage(aiResponse.getHint());
        msg.setIntent(TutoringMessage.Intent.NOT_APPLICABLE);
        msg.setMisconception(aiResponse.getMisconception());
        if (image != null) {
            msg.setImageUrl(image.imageUrl());
            msg.setImageAlt(image.alt());
            msg.setImageAttributionUrl(image.attributionUrl());
        }
        messageRepository.save(msg);
    }

    /**
     * Resolves AiTutorResponse#imageQuery (set by the LLM per-turn -- see
     * hint_verification_system.md's "imageQuery" field) into an actual
     * image via ImageLookupService. Returns null whenever the LLM didn't
     * ask for one, or when a lookup was attempted but nothing usable came
     * back -- ImageLookupService itself already swallows every failure, so
     * this never affects whether the turn's text hint gets sent.
     */
    private ImageLookupService.ImageResult attachVisualAid(String imageQuery) {
        if (imageQuery == null || imageQuery.isBlank()) {
            return null;
        }
        return imageLookupService.find(imageQuery);
    }

    private void applyImage(TutoringTurnResponse response, ImageLookupService.ImageResult image) {
        if (image == null) return;
        response.setImageUrl(image.imageUrl());
        response.setImageAlt(image.alt());
        response.setImageAttributionUrl(image.attributionUrl());
    }

    private TutoringTurnResponse toResponse(TutoringSession session, String aiMessage,
                                             TutoringMessage.Intent intent, String misconception, Double confidence) {
        TutoringTurnResponse response = new TutoringTurnResponse();
        response.setSessionId(session.getId());
        response.setAiMessage(aiMessage);
        response.setSessionStatus(session.getStatus().name());
        response.setHintLevel(session.getHintLevel());
        response.setAttemptCount(session.getAttemptCount());
        response.setClassifiedIntent(intent.name());
        response.setMisconception(misconception);
        response.setConfidence(confidence);
        return response;
    }
}