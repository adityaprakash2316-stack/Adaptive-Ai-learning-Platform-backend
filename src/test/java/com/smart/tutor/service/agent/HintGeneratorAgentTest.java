package com.smart.tutor.service.agent;

import com.smart.tutor.dto.AiTutorResponse;
import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptBuilderService;
import com.smart.tutor.service.rag.RetrieverService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Proves the actual mechanism behind "the backend feeds structured
 * reasoning/diagnosis/strategy context into the LLM prompt": when
 * {@code HintAgentInput} carries a non-blank {@code tutorPlanContext},
 * {@link HintGeneratorAgent} appends it to the prompt sent to {@link
 * LlmGateway}; when it doesn't (the common case today, since nothing in
 * the live turn flow builds a DecisionContext automatically), the prompt
 * is byte-for-byte what it was before this integration existed.
 */
class HintGeneratorAgentTest {

    @Test
    void appendsTutorPlanContextToThePromptWhenPresent() {
        PromptBuilderService promptBuilder = mock(PromptBuilderService.class);
        LlmGateway llmGateway = mock(LlmGateway.class);
        RetrieverService retrieverService = mock(RetrieverService.class);

        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildHintPrompt(any(), any(), any(), anyString(), anyBoolean(), any()))
                .thenReturn("base hint prompt");
        when(llmGateway.getStructuredTutorResponse(anyString(), anyString())).thenReturn(new AiTutorResponse());

        HintGeneratorAgent agent = new HintGeneratorAgent(promptBuilder, llmGateway, retrieverService);

        HintAgentInput input = new HintAgentInput(
                new Concept(), new TutoringSession(), new StudentMemoryContext(),
                "I don't get recursion", false, List.of("some rag chunk"),
                "Additional context from the reasoning/diagnosis/strategy pipeline:\n- Learning style: VISUAL");

        agent.run(input);

        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(llmGateway).getStructuredTutorResponse(anyString(), userPromptCaptor.capture());

        assertThat(userPromptCaptor.getValue())
                .startsWith("base hint prompt")
                .contains("Additional context from the reasoning/diagnosis/strategy pipeline")
                .contains("Learning style: VISUAL");
    }

    @Test
    void leavesThePromptUnchangedWhenNoTutorPlanContextIsAvailable() {
        PromptBuilderService promptBuilder = mock(PromptBuilderService.class);
        LlmGateway llmGateway = mock(LlmGateway.class);
        RetrieverService retrieverService = mock(RetrieverService.class);

        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildHintPrompt(any(), any(), any(), anyString(), anyBoolean(), any()))
                .thenReturn("base hint prompt");
        when(llmGateway.getStructuredTutorResponse(anyString(), anyString())).thenReturn(new AiTutorResponse());

        HintGeneratorAgent agent = new HintGeneratorAgent(promptBuilder, llmGateway, retrieverService);

        // The 5-arg convenience constructor -- what every pre-existing caller still uses --
        // defaults tutorPlanContext to null.
        HintAgentInput input = new HintAgentInput(
                new Concept(), new TutoringSession(), new StudentMemoryContext(),
                "I don't get recursion", false);

        agent.run(input);

        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(llmGateway).getStructuredTutorResponse(anyString(), userPromptCaptor.capture());

        assertThat(userPromptCaptor.getValue()).isEqualTo("base hint prompt");
    }
}
