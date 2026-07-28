package com.smart.tutor.service.decision;

/**
 * Every action DecisionEngine can choose for a tutoring turn. Nothing in
 * TutoringService (or any other service) picks between these directly --
 * they only act on whichever one DecisionEngine returns.
 */
public enum TutoringAction {
    ASK_HINT,
    MOVE_TO_VERIFICATION,
    KEEP_VERIFYING,
    FINALIZE_MASTERED,
    FINALIZE_SURFACE_ONLY,
    FINALIZE_STILL_CONFUSED,
    REDIRECT_PREREQUISITE,
    GENERATE_QUIZ,
    GENERATE_INTERVIEW_QUESTIONS,
    FINISH_SESSION
}
