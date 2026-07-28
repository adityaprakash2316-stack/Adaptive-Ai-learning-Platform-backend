package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.adaptation.AdaptationContext;
import com.smart.tutor.adaptation.AdaptationMapper;
import com.smart.tutor.adaptation.AdaptationMetrics;
import com.smart.tutor.adaptation.AdaptationResult;
import com.smart.tutor.adaptation.AdaptationService;
import com.smart.tutor.adaptation.AdaptationState;
import com.smart.tutor.adaptation.AdaptationStatistics;
import com.smart.tutor.adaptation.AdaptationSummary;
import com.smart.tutor.adaptation.BehaviorTimelineUpdater;
import com.smart.tutor.adaptation.FeatureStoreUpdater;
import com.smart.tutor.adaptation.KnowledgeGraphUpdater;
import com.smart.tutor.adaptation.LearningProfileUpdater;
import com.smart.tutor.adaptation.MemoryUpdater;
import com.smart.tutor.adaptation.dto.AdaptationDTO;
import com.smart.tutor.adaptation.dto.AdaptationUpdateRequest;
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

@WebMvcTest(AdaptationController.class)
class AdaptationControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdaptationService adaptationService;

    @MockBean
    private AdaptationMapper mapper;

    private AdaptationUpdateRequest updateRequest() {
        return new AdaptationUpdateRequest("tutor-1", 10L, 20L, "interaction-1", 0.6, 0.6, 0.6,
                "INFERRED", "CORRECT", "feedback-1", 0.8, 1.0, 1.0, List.of("strength"), List.of("weakness"),
                10, 5, 0.5, 6, 4, 3, "RUNNING", 15L);
    }

    private AdaptationResult result() {
        LearningProfileUpdater.ProfileChanges profileChanges = new LearningProfileUpdater.ProfileChanges(
                10L, "DEEP_LEARNER", 0.5, 0.6, 0.5, 0.6, List.of("strength"), List.of("weakness"));
        MemoryUpdater.MemorySummary memorySummary = new MemoryUpdater.MemorySummary(10L, "tutor-1",
                AdaptationState.PROFICIENT, 0.8, List.of("strength"), List.of("weakness"), 6, 4);
        KnowledgeGraphUpdater.GraphChanges graphChanges = new KnowledgeGraphUpdater.GraphChanges(10L,
                List.of("strength"), List.of("weakness"), 2);
        BehaviorTimelineUpdater.TimelineEntry timelineEntry = new BehaviorTimelineUpdater.TimelineEntry(99L, 10L,
                "tutor-1", AdaptationState.PROFICIENT, 0.8, LocalDateTime.now());
        FeatureStoreUpdater.FeatureUpdate featureUpdate = new FeatureStoreUpdater.FeatureUpdate(10L, 5L,
                List.of("overallSessionPerformance"), 1.0);
        AdaptationSummary summary = AdaptationSummary.of("headline", List.of());
        return AdaptationResult.of("adaptation-tutor-1", profileChanges, memorySummary, graphChanges, timelineEntry,
                featureUpdate, summary, 10L, "tutor-1");
    }

    private AdaptationDTO dto() {
        return new AdaptationDTO("adaptation-tutor-1", 10L, "tutor-1", "PROFICIENT", 0.8, 0.6, 0.6,
                List.of("strength"), List.of("weakness"), 6, 4, 99L, 5L,
                List.of("overallSessionPerformance"), "headline", List.of(), LocalDateTime.now());
    }

    @Test
    void updateReturns200WithMappedDto() throws Exception {
        when(adaptationService.update(any(AdaptationContext.class))).thenReturn(result());
        when(mapper.toDto(any(AdaptationResult.class))).thenReturn(dto());

        mockMvc.perform(post("/api/v1/adaptation/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.adaptationId").value("adaptation-tutor-1"))
                .andExpect(jsonPath("$.adaptationState").value("PROFICIENT"));
    }

    @Test
    void updateRejectsBlankTutorSessionId() throws Exception {
        AdaptationUpdateRequest request = new AdaptationUpdateRequest("", 10L, 20L, "interaction-1",
                0.6, 0.6, 0.6, "INFERRED", "CORRECT", "feedback-1", 0.8, 1.0, 1.0,
                List.of(), List.of(), 10, 5, 0.5, 6, 4, 3, "RUNNING", 15L);

        mockMvc.perform(post("/api/v1/adaptation/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateRejectsMissingStudentId() throws Exception {
        String bodyWithoutStudentId = "{"
                + "\"tutorSessionId\":\"tutor-1\","
                + "\"interactionId\":\"interaction-1\","
                + "\"accuracy\":0.6,"
                + "\"engagement\":0.6,"
                + "\"confidenceValue\":0.6,"
                + "\"confidenceSource\":\"INFERRED\","
                + "\"correctness\":\"CORRECT\","
                + "\"feedbackId\":\"feedback-1\","
                + "\"feedbackConfidenceOverall\":0.8,"
                + "\"feedbackConfidenceDataCompleteness\":1.0,"
                + "\"feedbackConfidenceSignalAgreement\":1.0,"
                + "\"totalSteps\":10,"
                + "\"completedSteps\":5,"
                + "\"completionFraction\":0.5,"
                + "\"conversationTurnCount\":6,"
                + "\"lessonDeliveryCount\":4,"
                + "\"responsesRecorded\":3,"
                + "\"tutorStatus\":\"RUNNING\","
                + "\"sessionDurationMinutes\":15"
                + "}";

        mockMvc.perform(post("/api/v1/adaptation/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithoutStudentId))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(adaptationService.historyForStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/adaptation/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(adaptationService.metricsSnapshot()).thenReturn(
                new AdaptationMetrics.AdaptationMetricsSnapshot(10, 2, 2, 2, 2, 2, 5, 3, 0.6));

        mockMvc.perform(get("/api/v1/adaptation/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAdaptationsApplied").value(10));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(adaptationService.statistics()).thenReturn(new AdaptationStatistics(0, 0.0, Map.of()));

        mockMvc.perform(get("/api/v1/adaptation/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAdaptationsRecorded").value(0));
    }
}
