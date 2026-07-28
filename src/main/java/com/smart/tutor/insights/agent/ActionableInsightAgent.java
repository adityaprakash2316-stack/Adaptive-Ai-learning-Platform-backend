package com.smart.tutor.insights.agent;

import com.smart.tutor.insights.TopicInsight;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import com.smart.tutor.service.agent.AiAgent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ActionableInsightAgent implements AiAgent<ActionableInsightAgentInput, ActionableInsightNarrative> {

    public static final String SYSTEM_PROMPT_NAME = "actionable_insights_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public ActionableInsightAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService,
                                   PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public ActionableInsightNarrative run(ActionableInsightAgentInput input) {
        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("actionable_insights_system"));

        String userPrompt = """
                Student mastery: %.2f
                Engagement: %.2f
                Accuracy: %.2f
                Weak topics: %s
                Strong topics: %s
                Goals: %d total, %d completed, %d on track, %d at risk
                """.formatted(
                input.masteryScore(), input.engagementScore(), input.accuracyScore(),
                names(input.weakTopics()), names(input.strongTopics()),
                input.goals().totalGoals(), input.goals().completedGoals(),
                input.goals().onTrackGoals(), input.goals().atRiskGoals());

        ActionableInsightNarrative fallback = new ActionableInsightNarrative();
        fallback.setPriorityActions(names(input.weakTopics()).isBlank()
                ? List.of("Keep up current practice pace.")
                : List.of("Review: " + names(input.weakTopics())));
        fallback.setStudyPlan("Spend short, focused sessions on the weakest topics before moving on.");
        fallback.setPredictedOutcome("Mastery should improve with consistent targeted practice.");
        fallback.setConfidence(0.0);
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, ActionableInsightNarrative.class, fallback);
    }

    private static String names(List<TopicInsight> topics) {
        return topics.stream().map(TopicInsight::conceptName).collect(Collectors.joining(", "));
    }
}
