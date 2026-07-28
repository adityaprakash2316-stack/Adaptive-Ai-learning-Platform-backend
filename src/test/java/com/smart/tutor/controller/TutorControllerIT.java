package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.adaptive.AdaptiveTutorService;
import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorMapper;
import com.smart.tutor.adaptive.TutorMetrics;
import com.smart.tutor.adaptive.TutorMetricsService;
import com.smart.tutor.adaptive.TutorResponse;
import com.smart.tutor.adaptive.TutorResult;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.adaptive.TutorStatistics;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.adaptive.dto.TutorDTO;
import com.smart.tutor.adaptive.dto.TutorSessionActionRequest;
import com.smart.tutor.adaptive.dto.TutorStartRequest;
import com.smart.tutor.execution.ExecutionPlan;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for {@link TutorController}, exercising each of the eight endpoints named in
 * the chapter brief's GENERATE APIs section through a real Spring MVC dispatch and JSON round
 * trip rather than direct method calls (see {@code TutorControllerTest} for the pure-Mockito
 * unit-test counterpart). Every service collaborator is still a {@code @MockBean} -- this test's
 * purpose is validating the HTTP layer (routing, status codes, request validation, JSON shape),
 * not re-testing service logic already covered elsewhere in this batch. Mirrors {@code
 * ExecutionControllerIT} in Chapter 9F.
 */
@WebMvcTest(TutorController.class)
class TutorControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdaptiveTutorService adaptiveTutorService;

    @MockBean
    private TutorMapper mapper;

    @MockBean
    private TutorSessionService sessionService;

    @MockBean
    private TutorMetricsService metricsService;

    private TutorStartRequest.StepView stepView(int number) {
        return new TutorStartRequest.StepView(
                number, "INTRODUCTION", "description", "objective", "outcome", 5, List.of(), "MEDIUM");
    }

    private TutorStartRequest startRequest() {
        return new TutorStartRequest(
                "exec-1", "plan-1", 10L, 20L,
                List.of(stepView(1)), List.of(), 10, LocalDateTime.now());
    }

    private TutorResult sampleResult() {
        return new TutorResult(
                "tutor-1", 1, TutorStatus.RUNNING,
                TutorResponse.forStep("tutor-1", null, false, false, TutorStatus.RUNNING),
                0.0, 0.0, "objective", LocalDateTime.now(), 10L);
    }

    private TutorDTO sampleDto() {
        return new TutorDTO(
                "tutor-1", 10L, 1, "RUNNING", "INTRODUCTION", "OPENING", "objective",
                "description", false, false, 0.0, 0.0, LocalDateTime.now());
    }

    @Test
    void startReturns201WithMappedDto() throws Exception {
        when(adaptiveTutorService.start(any(ExecutionPlan.class), eq(10L))).thenReturn(sampleResult());
        when(mapper.toDto(any(TutorResult.class))).thenReturn(sampleDto());

        mockMvc.perform(post("/api/v1/tutor/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startRequest())))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.tutorSessionId").value("tutor-1"))
                .andExpect(jsonPath("$.studentId").value(10));
    }

    @Test
    void startRejectsBlankExecutionPlanId() throws Exception {
        TutorStartRequest invalid = new TutorStartRequest(
                "", "plan-1", 10L, 20L, List.of(stepView(1)), List.of(), 10, LocalDateTime.now());

        mockMvc.perform(post("/api/v1/tutor/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void startRejectsEmptySteps() throws Exception {
        TutorStartRequest invalid = new TutorStartRequest(
                "exec-1", "plan-1", 10L, 20L, List.of(), List.of(), 10, LocalDateTime.now());

        mockMvc.perform(post("/api/v1/tutor/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pauseReturnsOkWithMappedDto() throws Exception {
        when(adaptiveTutorService.pause("tutor-1")).thenReturn(sampleResult());
        when(mapper.toDto(any(TutorResult.class))).thenReturn(sampleDto());

        mockMvc.perform(post("/api/v1/tutor/pause")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TutorSessionActionRequest("tutor-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tutorSessionId").value("tutor-1"));
    }

    @Test
    void pauseRejectsBlankSessionId() throws Exception {
        mockMvc.perform(post("/api/v1/tutor/pause")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TutorSessionActionRequest(""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resumeReturnsOk() throws Exception {
        when(adaptiveTutorService.resume("tutor-1")).thenReturn(sampleResult());
        when(mapper.toDto(any(TutorResult.class))).thenReturn(sampleDto());

        mockMvc.perform(post("/api/v1/tutor/resume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TutorSessionActionRequest("tutor-1"))))
                .andExpect(status().isOk());
    }

    @Test
    void endReturnsOk() throws Exception {
        when(adaptiveTutorService.end("tutor-1")).thenReturn(sampleResult());
        when(mapper.toDto(any(TutorResult.class))).thenReturn(sampleDto());

        mockMvc.perform(post("/api/v1/tutor/end")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TutorSessionActionRequest("tutor-1"))))
                .andExpect(status().isOk());
    }

    @Test
    void sessionReturnsOkWithMappedDto() throws Exception {
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(0);
        TutorSession session = new TutorSession(
                "tutor-1", 10L, 20L, context, state, List.of(), LocalDateTime.now(), LocalDateTime.now());
        when(sessionService.current("tutor-1")).thenReturn(session);
        when(mapper.toDto(session)).thenReturn(sampleDto());

        mockMvc.perform(get("/api/v1/tutor/session/tutor-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tutorSessionId").value("tutor-1"));
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(sessionService.historyFor(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/tutor/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(metricsService.metrics())
                .thenReturn(new TutorMetrics.TutorMetricsSnapshot(1, 0, 0, 0, 0.0));

        mockMvc.perform(get("/api/v1/tutor/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSessionsStarted").value(1));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(metricsService.statistics()).thenReturn(new TutorStatistics(0, 0.0, Map.of()));

        mockMvc.perform(get("/api/v1/tutor/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSessions").value(0));
    }
}
