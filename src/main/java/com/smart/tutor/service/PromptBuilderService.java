package com.smart.tutor.service;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;
import org.springframework.stereotype.Service;

@Service
public class PromptBuilderService {

    private final DifficultyPolicy difficultyEngine;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public PromptBuilderService(DifficultyPolicy difficultyEngine, PromptTemplateService promptTemplateService,
                                 PromptLibrary promptLibrary) {
        this.difficultyEngine = difficultyEngine;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    public static final String SYSTEM_PROMPT_NAME = "hint_verification_system_prompt";

    // Precedence: DB-active PromptVersion (if one exists) wins, otherwise the
    // file-backed default from resources/prompts/hint_verification_system.md.
    public String buildSystemPrompt() {
        return promptTemplateService.getActiveOrDefault(SYSTEM_PROMPT_NAME, promptLibrary.get("hint_verification_system"));
    }

    public String buildHintPrompt(Concept concept, TutoringSession session, StudentMemoryContext memory,
                                   String studentMessage, boolean isShortcutSeeking, java.util.List<String> retrievedContext) {
        StringBuilder sb = new StringBuilder();
        sb.append(memory.toCompressedPromptSummary()).append("\n");
        sb.append("Concept: ").append(concept.getName()).append("\n");
        sb.append("Description: ").append(concept.getDescription()).append("\n");
        sb.append("Common misconception for this concept: ").append(concept.getCommonMisconception()).append("\n");
        sb.append("Current hint level: ").append(session.getHintLevel()).append("\n");
        sb.append("Attempt count: ").append(session.getAttemptCount()).append("\n");
        sb.append(difficultyEngine.instructionFor(memory.getCurrentConceptMastery())).append("\n");
        if (retrievedContext != null && !retrievedContext.isEmpty()) {
            sb.append("Retrieved course material (ground your hint in this instead of general knowledge where relevant):\n");
            for (String chunk : retrievedContext) {
                sb.append("---\n").append(chunk).append("\n");
            }
        }
        sb.append("Student's latest message: \"").append(studentMessage).append("\"\n");

        if (isShortcutSeeking) {
            sb.append("The student is trying to skip ahead / get the answer without ")
              .append("working for it. Do NOT increase the hint level or give the answer. ")
              .append("Gently redirect them back to reasoning about the problem themselves.\n");
        } else {
            sb.append("The student appears to be genuinely engaging. Respond at the ")
              .append("current hint level, guiding them with a question rather than an answer.\n");
        }
        return sb.toString();
    }

    /**
     * Opening message for a brand-new TutoringSession -- previously a fixed
     * template string built with no LLM call and no memory lookup at all
     * (see TutoringService#startSession's history). This is the fix for
     * that: same memory summary buildHintPrompt already injects into every
     * mid-session turn, now used for the FIRST message too, with an
     * explicit instruction to proactively surface it (a weak concept, a
     * recent misconception, the last topic taught) rather than only ever
     * using it silently to shape tone/examples.
     */
    public String buildOpenerPrompt(Concept concept, StudentMemoryContext memory) {
        StringBuilder sb = new StringBuilder();
        sb.append(memory.toCompressedPromptSummary()).append("\n");
        sb.append("Concept for this new session: ").append(concept.getName()).append("\n");
        sb.append("Description: ").append(concept.getDescription()).append("\n");
        sb.append(difficultyEngine.instructionFor(memory.getCurrentConceptMastery())).append("\n");
        sb.append("""
            This is the very first message of a brand-new tutoring session -- the
            student hasn't said anything yet. Write a short, warm opening message
            (the "hint" field) that starts the lesson on the concept above.

            If the student memory above lists a weak concept, a recent
            misconception, or shows this student has struggled with something
            clearly related to this concept before, proactively bring it up by
            name and offer to address it, e.g. "Last time you struggled with X --
            want to revisit that before we dive into Y?" -- do not wait for the
            student to bring it up themselves. If nothing in the memory is
            relevant to this concept, skip that and just ask an inviting opening
            question about what the student already knows or what happens first.

            Never give the answer away in this opener. Set nextState to ACTIVE
            and confidence to how well-formed you judge this opening message to
            be (not a rating of the student, since they haven't said anything
            yet).
            """);
        return sb.toString();
    }

    public String buildVerificationPrompt(Concept concept, TutoringSession session,
                                           StudentMemoryContext memory, String studentAnswer) {
        String[] probes = {
                "Ask the student to explain WHY their answer works, not just restate it.",
                "Give the student a transfer question: a new scenario that uses the same concept differently.",
                "Set a misconception trap related to: " + concept.getCommonMisconception()
                        + ". See if the student falls for it or catches it."
        };
        int round = Math.min(session.getVerificationRound(), probes.length - 1);

        return memory.toCompressedPromptSummary() + "\n" + """
            Concept: %s
            Verification round: %d
            Student's answer: "%s"
            %s

            %s

            If this is the final round and the student has demonstrated real
            understanding across rounds, set nextState to MASTERED.
            If they got the mechanics right but couldn't explain reasoning, use
            SURFACE_ONLY. If they're clearly lost, use STILL_CONFUSED.
            Otherwise keep nextState as VERIFYING to continue probing.
            Only propose a terminal state (MASTERED/SURFACE_ONLY/STILL_CONFUSED) if
            your confidence is genuinely high -- if you're unsure, keep VERIFYING
            and set a lower confidence score instead of guessing.
            """.formatted(concept.getName(), session.getVerificationRound(), studentAnswer,
                    difficultyEngine.instructionFor(memory.getCurrentConceptMastery()), probes[round]);
    }

}