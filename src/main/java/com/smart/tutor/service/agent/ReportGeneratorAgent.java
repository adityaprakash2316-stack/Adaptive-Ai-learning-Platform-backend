package com.smart.tutor.service.agent;

import com.smart.tutor.dto.ReportNarrative;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import org.springframework.stereotype.Component;

@Component
public class ReportGeneratorAgent implements AiAgent<ReportAgentInput, ReportNarrative> {

    public static final String SYSTEM_PROMPT_NAME = "report_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public ReportGeneratorAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService, PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public ReportNarrative run(ReportAgentInput input) {
        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("report_system"));

        var d = input.dashboard();
        String userPrompt = """
            Report period: %s
            Overall mastery: %.1f%%
            Weak topics: %s
            Strong topics: %s
            Hint usage total: %d
            Learning streak (days): %d
            Time spent (minutes): %d
            """.formatted(
                input.periodType(), d.getOverallMasteryPercent(), d.getWeakTopics(), d.getStrongTopics(),
                d.getTotalHintUsage(), d.getLearningStreakDays(), d.getTotalTimeSpentMinutes()
        );

        ReportNarrative fallback = new ReportNarrative();
        fallback.setRecommendedTopics(d.getWeakTopics());
        fallback.setStudyPlan("Focus on the listed weak topics with short, daily practice sessions.");
        fallback.setPredictedImprovement("Consistent practice on weak topics should raise mastery noticeably within the next period.");
        fallback.setConfidence(0.0);
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, ReportNarrative.class, fallback);
    }
}
