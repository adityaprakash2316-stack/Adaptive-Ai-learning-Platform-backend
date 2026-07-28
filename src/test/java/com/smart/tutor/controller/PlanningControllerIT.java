package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.planning.ExecutionPlanningService;
import com.smart.tutor.planning.PlanningAuditService;
import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningConfidence;
import com.smart.tutor.planning.PlanningExplanation;
import com.smart.tutor.planning.PlanningHistoryService;
import com.smart.tutor.planning.PlanningMapper;
import com.smart.tutor.planning.PlanningMetrics;
import com.smart.tutor.planning.PlanningMetricsService;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.planning.PlanningSequence;
import com.smart.tutor.planning.PlanningStatistics;
import com.smart.tutor.planning.PlanningStep;
import com.smart.tutor.planning.PlanningSummary;
import com.smart.tutor.planning.dto.PlanningCreateRequest;
import com.smart.tutor.planning.dto.PlanningDTO;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategyType;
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
 * Integration test for {@link PlanningController}, exercising each endpoint through a real
 * Spring MVC dispatch and JSON round trip rather than direct method calls (see {@code
 * PlanningControllerTest} for the pure-Mockito unit-test counterpart). Every service
 * collaborator is still a {@code @MockBean} -- this test's purpose is validating the HTTP
 * layer (routing, status codes, request validation, JSON shape), not re-testing service logic
 * already covered elsewhere in this batch.
 */
@WebMvcTest(PlanningController.class)
class PlanningControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExecutionPlanningService executionPlanningService;

    @MockBean
    private PlanningMapper mapper;

    @MockBean
    private PlanningHistoryService historyService;

    @MockBean
    private PlanningAuditService auditService;

    @MockBean
    private PlanningMetricsService metricsService;

    private PlanningBlueprint sampleBlueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    @Test
    void createReturns201WithMappedDto() throws Exception {
        PlanningCreateRequest request = new PlanningCreateRequest(
                "strategy-1", 10L, 20L, "diag-1", "VISUAL_LEARNING",
                0.8, true, 0.8, "reason", List.of(), LocalDateTime.now());
        PlanningDTO dto = new PlanningDTO(
                "plan-1", 10L, 20L, "strategy-1", "VISUAL_LEARNING", 0.8, true, "GENTLE",
                List.of(), null, null, null, "headline", List.of(), LocalDateTime.now());

        when(executionPlanningService.plan(any(StrategyResult.class))).thenReturn(sampleBlueprint());
        when(mapper.toDto(any(PlanningBlueprint.class))).thenReturn(dto);

        mockMvc.perform(post("/api/v1/planning/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.blueprintId").value("plan-1"))
                .andExpect(jsonPath("$.studentId").value(10));
    }

    @Test
    void createRejectsBlankStrategyId() throws Exception {
        PlanningCreateRequest invalid = new PlanningCreateRequest(
                "", 10L, 20L, "diag-1", "VISUAL_LEARNING",
                0.8, true, 0.8, "reason", List.of(), LocalDateTime.now());

        mockMvc.perform(post("/api/v1/planning/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(historyService.forStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/planning/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(metricsService.metrics())
                .thenReturn(new PlanningMetrics.PlanningMetricsSnapshot(1, 0, 0.8, Map.of()));

        mockMvc.perform(get("/api/v1/planning/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPlansCreated").value(1));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(metricsService.statistics()).thenReturn(PlanningStatistics.empty());

        mockMvc.perform(get("/api/v1/planning/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPlans").value(0));
    }

    @Test
    void auditWithoutParamsReturnsRecent() throws Exception {
        when(auditService.recent()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/planning/audit"))
                .andExpect(status().isOk());
    }

    @Test
    void auditWithStudentIdParamReturnsFilteredList() throws Exception {
        when(auditService.forStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/planning/audit").param("studentId", "10"))
                .andExpect(status().isOk());
    }
}
