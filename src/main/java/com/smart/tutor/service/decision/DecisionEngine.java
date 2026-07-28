package com.smart.tutor.service.decision;

import com.smart.tutor.dto.AiTutorResponse;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.service.KnowledgeGraphService;
import com.smart.tutor.service.agent.InterviewQuestionAgent;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Decision Engine (Phase 1, item 2) -- the brain of the backend.
 *
 * Reads state (session, confidence, knowledge graph) and decides the next
 * tutoring action. No controller and no AI agent makes these calls --
 * they only ever consume a TutoringAction this class produced.
 *
 * This is intentionally a pure decision-maker: it never touches a
 * repository for writes, never calls an agent, and never publishes an
 * event. TutoringService is still the one that persists state and fires
 * events -- DecisionEngine just tells it what the state transition should
 * be, given inputs that are already in hand.
 */
@Component
public class DecisionEngine {

    private static final int MAX_HINT_LEVEL = 3;
    static final int MAX_VERIFICATION_ROUNDS = 3;

    private static final Set<String> VALID_STATES = Set.of(
            "ACTIVE", "VERIFYING", "MASTERED", "SURFACE_ONLY", "STILL_CONFUSED");
    private static final Set<String> TERMINAL_STATES = Set.of(
            "MASTERED", "SURFACE_ONLY", "STILL_CONFUSED");

    private final KnowledgeGraphService knowledgeGraphService;

    public DecisionEngine(KnowledgeGraphService knowledgeGraphService) {
        this.knowledgeGraphService = knowledgeGraphService;
    }

    /**
     * "Should redirect prerequisite?" -- read the knowledge graph before a
     * session even starts and decide which concept the student actually
     * needs to work on.
     */
    public Concept decideStartingConcept(Long studentId, Concept requestedConcept) {
        return knowledgeGraphService.findWeakestUpstreamConcept(studentId, requestedConcept.getId())
                .orElse(requestedConcept);
    }

    /**
     * "Should ask hint?" -- for a session currently ACTIVE. Owns hint-level
     * and attempt-count progression, and whether the proposed move to
     * VERIFYING is honored (shortcut-seeking / suspected cheating always
     * keeps the student in ACTIVE, regardless of what the AI proposed).
     */
    public ActiveTurnDecision decideActiveTurnOutcome(TutoringSession session, AiTutorResponse aiResponse,
                                                       boolean forceExtraReasoning) {
        int nextAttemptCount = session.getAttemptCount() + 1;
        int nextHintLevel = session.getHintLevel();
        if (!forceExtraReasoning && nextHintLevel < MAX_HINT_LEVEL) {
            nextHintLevel++;
        }

        String proposedState = normalizeState(aiResponse.getNextState());
        boolean moveToVerifying = "VERIFYING".equals(proposedState) && !forceExtraReasoning;

        TutoringAction action = moveToVerifying ? TutoringAction.MOVE_TO_VERIFICATION : TutoringAction.ASK_HINT;
        return new ActiveTurnDecision(action, nextHintLevel, nextAttemptCount, moveToVerifying);
    }

    /**
     * "Should verify? Should finish session?" -- for a session currently
     * VERIFYING. A terminal verdict is only honored if the AI was
     * confident enough (Confidence Layer, enforced upstream by
     * AgentOrchestrator/AiResponseValidator); otherwise verification
     * continues, capped so a session can never loop forever.
     */
    public VerifyingTurnDecision decideVerifyingTurnOutcome(TutoringSession session, AiTutorResponse aiResponse,
                                                             boolean confidentEnough) {
        String proposedState = normalizeState(aiResponse.getNextState());

        if (TERMINAL_STATES.contains(proposedState) && confidentEnough) {
            TutoringAction action = switch (proposedState) {
                case "MASTERED" -> TutoringAction.FINALIZE_MASTERED;
                case "SURFACE_ONLY" -> TutoringAction.FINALIZE_SURFACE_ONLY;
                default -> TutoringAction.FINALIZE_STILL_CONFUSED;
            };
            return VerifyingTurnDecision.terminal(action, TutoringSession.Status.valueOf(proposedState));
        }

        int nextRound = session.getVerificationRound() + 1;
        if (nextRound >= MAX_VERIFICATION_ROUNDS) {
            // Capped out without a confident verdict -- finish the session rather
            // than looping forever.
            return VerifyingTurnDecision.terminal(TutoringAction.FINALIZE_SURFACE_ONLY, TutoringSession.Status.SURFACE_ONLY);
        }
        return VerifyingTurnDecision.keepVerifying(nextRound);
    }

    /** "Should generate quiz or interview-style questions?" */
    public TutoringAction decideQuizStrategy(double masteryScore) {
        return masteryScore >= InterviewQuestionAgent.MASTERY_THRESHOLD_FOR_INTERVIEW_MODE
                ? TutoringAction.GENERATE_INTERVIEW_QUESTIONS
                : TutoringAction.GENERATE_QUIZ;
    }

    private String normalizeState(String state) {
        if (state == null) return "ACTIVE";
        String upper = state.trim().toUpperCase();
        return VALID_STATES.contains(upper) ? upper : "ACTIVE";
    }

    public record ActiveTurnDecision(TutoringAction action, int nextHintLevel, int nextAttemptCount,
                                      boolean moveToVerifying) {}

    public record VerifyingTurnDecision(TutoringAction action, TutoringSession.Status terminalStatus,
                                         Integer nextVerificationRound) {
        static VerifyingTurnDecision terminal(TutoringAction action, TutoringSession.Status status) {
            return new VerifyingTurnDecision(action, status, null);
        }

        static VerifyingTurnDecision keepVerifying(int nextRound) {
            return new VerifyingTurnDecision(TutoringAction.KEEP_VERIFYING, null, nextRound);
        }

        public boolean isTerminal() { return terminalStatus != null; }
    }
}
