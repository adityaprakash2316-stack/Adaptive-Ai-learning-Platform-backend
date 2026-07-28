package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionContext;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionMapper;
import com.smart.tutor.interaction.InteractionMetrics;
import com.smart.tutor.interaction.InteractionResult;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionService;
import com.smart.tutor.interaction.InteractionStatistics;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.interaction.dto.InteractionDTO;
import com.smart.tutor.interaction.dto.InteractionEvaluateRequest;
import com.smart.tutor.interaction.dto.InteractionRespondRequest;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for {@link InteractionController} (Chapter 10D -- Student Interaction Engine,
 * "Integration Tests" category from the chapter brief's TESTING section), exercising each of the
 * five endpoints named in the chapter brief's GENERATE APIs section through a real Spring MVC
 * dispatch and JSON round trip rather than direct method calls (see {@code
 * InteractionControllerTest} for the pure-Mockito unit-test counterpart). Every service
 * collaborator is still a {@code @MockBean} -- this test's purpose is validating the HTTP layer
 * (routing, status codes, request validation, JSON shape), not re-testing service logic already
 * covered elsewhere in this chapter. Mirrors {@code LessonControllerIT} in Chapter 10C.
 */
@WebMvcTest(InteractionController.class)
class InteractionControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InteractionService interactionService;

    @MockBean
    private InteractionMapper mapper;

    @MockBean
    private TutorSessionService tutorSessionService;

    private TutorSession session() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "PRACTICE", "PRACTICE", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private InteractionResult result() {
        InteractionEvaluation evaluation = new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.8),
                InteractionScore.of(0.9),
                InteractionScore.of(1.0),
                InteractionScore.of(1.0),
                InteractionScore.of(0.95));
        return InteractionResult.of("interaction-tutor-1-1", evaluation, 1, LessonType.PRACTICE_INSTRUCTION,
                InteractionSummary.of("Correct answer, high confidence."), 10L, 20L);
    }

    private InteractionDTO dto() {
        return new InteractionDTO("interaction-tutor-1-1", 10L, 20L, 0.95, "HIGH", 1.0, 0.8, "HIGH",
                0.9, 1.0, 1.0, "CORRECT", 1, "PRACTICE_INSTRUCTION", "Correct answer, high confidence.",
                null, LocalDateTime.now());
    }

    @Test
    void respondReturns200WithMappedDto() throws Exception {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(interactionService.respond(any(InteractionContext.class))).thenReturn(result());
        when(mapper.toDto(any(InteractionResult.class))).thenReturn(dto());

        InteractionRespondRequest request = new InteractionRespondRequest("tutor-1", 1,
                "PRACTICE_INSTRUCTION", "42", false, 5000L, 1, "42", null);

        mockMvc.perform(post("/api/v1/interaction/respond")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.interactionId").value("interaction-tutor-1-1"))
                .andExpect(jsonPath("$.correctness").value("CORRECT"));
    }

    @Test
    void respondRejectsBlankTutorSessionId() throws Exception {
        InteractionRespondRequest request = new InteractionRespondRequest("", 1,
                "PRACTICE_INSTRUCTION", "42", false, 5000L, 1, "42", null);

        mockMvc.perform(post("/api/v1/interaction/respond")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void respondRejectsMissingAttemptNumber() throws Exception {
        String bodyWithoutAttemptNumber = "{"
                + "\"tutorSessionId\":\"tutor-1\","
                + "\"currentExecutionStep\":1,"
                + "\"currentLessonType\":\"PRACTICE_INSTRUCTION\","
                + "\"responseText\":\"42\","
                + "\"skipped\":false,"
                + "\"responseTimeMillis\":5000"
                + "}";

        mockMvc.perform(post("/api/v1/interaction/respond")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithoutAttemptNumber))
                .andExpect(status().isBadRequest());
    }

    @Test
    void evaluateReturns200WithMappedDto() throws Exception {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(interactionService.evaluate(any(InteractionContext.class))).thenReturn(result());
        when(mapper.toDto(any(InteractionResult.class))).thenReturn(dto());

        InteractionEvaluateRequest request = new InteractionEvaluateRequest("tutor-1", 1,
                "PRACTICE_INSTRUCTION", "42", false, 5000L, 1, "42", null);

        mockMvc.perform(post("/api/v1/interaction/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interactionId").value("interaction-tutor-1-1"));
    }

    @Test
    void evaluateRejectsBlankTutorSessionId() throws Exception {
        InteractionEvaluateRequest request = new InteractionEvaluateRequest("", 1,
                "PRACTICE_INSTRUCTION", "42", false, 5000L, 1, "42", null);

        mockMvc.perform(post("/api/v1/interaction/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(interactionService.historyForStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/interaction/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(interactionService.metricsSnapshot())
                .thenReturn(new InteractionMetrics.InteractionMetricsSnapshot(1, 4, 2, 1, 1, 0, 0, 0.7, 0.5));

        mockMvc.perform(get("/api/v1/interaction/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInteractionsStarted").value(1));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(interactionService.statistics()).thenReturn(new InteractionStatistics(0, 0.0, Map.of()));

        mockMvc.perform(get("/api/v1/interaction/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInteractionTracks").value(0));
    }
}
