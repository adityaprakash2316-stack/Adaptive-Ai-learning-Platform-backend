package com.smart.tutor.service;

import com.smart.tutor.model.Concept;
import org.springframework.stereotype.Service;

@Service
public class QuizPromptBuilderService {

    private final DifficultyPolicy difficultyEngine;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public static final String SYSTEM_PROMPT_NAME = "quiz_system_prompt";

    public QuizPromptBuilderService(DifficultyPolicy difficultyEngine, PromptTemplateService promptTemplateService,
                                     PromptLibrary promptLibrary) {
        this.difficultyEngine = difficultyEngine;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    public String buildSystemPrompt() {
        return promptTemplateService.getActiveOrDefault(SYSTEM_PROMPT_NAME, promptLibrary.get("quiz_system"));
    }

    public String buildQuizPrompt(Concept concept, double masteryScore, int count, String requestedType) {
        String difficultyGuidance = difficultyEngine.instructionFor(masteryScore);

        String typeGuidance = requestedType != null
                ? "Generate all questions as type: " + requestedType + "."
                : "Mix question types across MCQ, CODING, SCENARIO, and FILL_IN_BLANK as appropriate for the concept.";

        return """
            Concept: %s
            Description: %s
            Common misconception to probe for: %s
            Number of questions to generate: %d
            %s
            %s
            Every question must include a teaching-oriented explanation, not just
            "correct"/"incorrect".
            """.formatted(concept.getName(), concept.getDescription(), concept.getCommonMisconception(),
                count, difficultyGuidance, typeGuidance);
    }

    public String buildInterviewPrompt(Concept concept, double masteryScore, int count) {
        return """
            Concept: %s
            Description: %s
            Student mastery score: %.2f (this is high enough to warrant interview-level questions)

            Generate %d interview-quality questions of type INTERVIEW, progressively
            increasing in difficulty (EASY -> MEDIUM -> HARD). Cover a mix of styleTag
            values such as "Google-style", "Amazon-style", "System Design", "Coding",
            "Theory", and "Behavioral" where relevant to this concept. Each question
            needs a model answer in correctAnswer and a teaching explanation.
            """.formatted(concept.getName(), concept.getDescription(), masteryScore, count);
    }
}
