package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.feedback.FeedbackMapper;
import com.smart.tutor.feedback.FeedbackMetrics;
import com.smart.tutor.feedback.FeedbackRecommendation;
import com.smart.tutor.feedback.FeedbackResult;
import com.smart.tutor.feedback.FeedbackService;
import com.smart.tutor.feedback.FeedbackStatistics;
import com.smart.tutor.feedback.ReflectionContext;
import com.smart.tutor.feedback.ReflectionSummary;
import com.smart.tutor.feedback.dto.FeedbackDTO;
import com.smart.tutor.feedback.dto.FeedbackGenerateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for {@link FeedbackController} (Chapter 10E -- Feedback &amp; Reflection
 * Engine, "Integration Tests" category from the chapter brief's TESTING section), exercising each
 * of the four endpoints named in the chapter brief's GENERATE APIs section through a real Spring
 * MVC dispatch and JSON round trip rather than direct method calls (see {@code
 * FeedbackControllerTest} for the pure-Mockito unit-test counterpart). Every service collaborator
 * is still a {@code @MockBean} -- this test's purpose is validating the HTTP layer (routing,
 * status codes, request validation, JSON shape), not re-testing service logic already covered
 * elsewhere in this chapter. Mirrors {@code InteractionControllerIT} in Chapter 10D.
 */
@WebMvcTest(FeedbackController.class)
class FeedbackControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FeedbackService feedbackService;

    @MockBean
    private FeedbackMapper mapper;

    private FeedbackGenerateRequest generateRequest() {
        return new FeedbackGenerateRequest("tutor-1", 10L, 20L, "interaction-1", 0.6, 0.6, 0.6,
                "INFERRED", 0.6, 0.6, 0.6, "CORRECT", "headline", null, 3, 10,
                "PRACTICE_INSTRUCTION", "lesson-1", "RUNNING", false, false, 3);
    }

    private FeedbackResult result() {
        FeedbackConfidence confidence = new FeedbackConfidence(0.8, 1.0, 1.0);
        FeedbackRecommendation recommendation = FeedbackRecommendation.of(
                "recommendation", "rationale", FeedbackRecommendation.Priority.LOW);
        return FeedbackResult.of("feedback-tutor-1-interaction-1", "message",
                FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK,
                ReflectionSummary.of("headline", List.of()), "motivation",
                List.of("Strong participation"), List.of("Explain base cases"), recommendation,
                "session summary", confidence, 10L, 20L);
    }

    private FeedbackDTO dto() {
        return new FeedbackDTO("feedback-tutor-1-interaction-1", 10L, 20L, "message",
                "CORRECT_ANSWER_FEEDBACK", "headline", List.of(), "motivation",
                List.of("Strong participation"), List.of("Explain base cases"), "recommendation",
                "LOW", "session summary", 0.8, true, LocalDateTime.now());
    }

    @Test
    void generateReturns200WithMappedDto() throws Exception {
        when(feedbackService.generate(any(ReflectionContext.class))).thenReturn(result());
        when(mapper.toDto(any(FeedbackResult.class))).thenReturn(dto());

        mockMvc.perform(post("/api/v1/feedback/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(generateRequest())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.feedbackId").value("feedback-tutor-1-interaction-1"))
                .andExpect(jsonPath("$.feedbackType").value("CORRECT_ANSWER_FEEDBACK"));
    }

    @Test
    void generateRejectsBlankTutorSessionId() throws Exception {
        FeedbackGenerateRequest request = new FeedbackGenerateRequest("", 10L, 20L, "interaction-1",
                0.6, 0.6, 0.6, "INFERRED", 0.6, 0.6, 0.6, "CORRECT", "headline", null, 3, 10,
                "PRACTICE_INSTRUCTION", "lesson-1", "RUNNING", false, false, 3);

        mockMvc.perform(post("/api/v1/feedback/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void generateRejectsMissingStudentId() throws Exception {
        String bodyWithoutStudentId = "{"
                + "\"tutorSessionId\":\"tutor-1\","
                + "\"interactionId\":\"interaction-1\","
                + "\"interactionScore\":0.6,"
                + "\"accuracy\":0.6,"
                + "\"confidenceValue\":0.6,"
                + "\"confidenceSource\":\"INFERRED\","
                + "\"engagement\":0.6,"
                + "\"participation\":0.6,"
                + "\"completionScore\":0.6,"
                + "\"correctness\":\"CORRECT\","
                + "\"summaryHeadline\":\"headline\","
                + "\"tutorStatus\":\"RUNNING\""
                + "}";

        mockMvc.perform(post("/api/v1/feedback/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithoutStudentId))
                .andExpect(status().isBadRequest());
    }

    @Test
    void generateRejectsOutOfRangeAccuracy() throws Exception {
        FeedbackGenerateRequest request = new FeedbackGenerateRequest("tutor-1", 10L, 20L, "interaction-1",
                0.6, 1.5, 0.6, "INFERRED", 0.6, 0.6, 0.6, "CORRECT", "headline", null, 3, 10,
                "PRACTICE_INSTRUCTION", "lesson-1", "RUNNING", false, false, 3);

        mockMvc.perform(post("/api/v1/feedback/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(feedbackService.historyForStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/feedback/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(feedbackService.metricsSnapshot()).thenReturn(
                new FeedbackMetrics.FeedbackMetricsSnapshot(10, 4, 2, 1, 1, 1, 1, 1, 0.75, 0.6, 0.8));

        mockMvc.perform(get("/api/v1/feedback/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFeedbackGenerated").value(10));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(feedbackService.statistics()).thenReturn(new FeedbackStatistics(0, 0.0, 0.0, Map.of()));

        mockMvc.perform(get("/api/v1/feedback/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFeedbackGenerated").value(0));
    }
}
