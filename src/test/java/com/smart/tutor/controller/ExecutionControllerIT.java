package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.execution.ExecutionAuditService;
import com.smart.tutor.execution.ExecutionHistoryService;
import com.smart.tutor.execution.ExecutionMapper;
import com.smart.tutor.execution.ExecutionMetrics;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionPlanService;
import com.smart.tutor.execution.ExecutionStatistics;
import com.smart.tutor.execution.dto.ExecutionDTO;
import com.smart.tutor.execution.dto.ExecutionGenerateRequest;
import com.smart.tutor.planning.PlanningBlueprint;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test for {@link ExecutionController}, exercising each of the five endpoints named
 * in the chapter brief's GENERATE APIs section through a real Spring MVC dispatch and JSON round
 * trip rather than direct method calls (see {@code ExecutionControllerTest} for the pure-Mockito
 * unit-test counterpart). Every service collaborator is still a {@code @MockBean} -- this test's
 * purpose is validating the HTTP layer (routing, status codes, request validation, JSON shape),
 * not re-testing service logic already covered elsewhere in this batch. Mirrors {@code
 * PlanningControllerIT} in Chapter 9E.
 */
@WebMvcTest(ExecutionController.class)
class ExecutionControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExecutionPlanService executionPlanService;

    @MockBean
    private ExecutionMapper mapper;

    @MockBean
    private ExecutionHistoryService historyService;

    @MockBean
    private ExecutionAuditService auditService;

    @MockBean
    private ExecutionMetrics metrics;

    private ExecutionGenerateRequest sampleRequest() {
        return new ExecutionGenerateRequest(
                "plan-1", 10L, 20L, "strategy-1", "VISUAL_LEARNING",
                0.8, 0.8, 1.0,
                List.of(new ExecutionGenerateRequest.StepView(1, "INTRODUCTION", "Introduce Concept", "desc")),
                "GENTLE", null, null, null, "headline", List.of(), LocalDateTime.now());
    }

    private ExecutionPlan samplePlan() {
        return new ExecutionPlan(
                "exec-1", "plan-1", 10L, 20L, List.of(), List.of(),
                new com.smart.tutor.execution.ExecutionConfidence(0.8, 0.8, 1.0),
                com.smart.tutor.execution.ExecutionSummary.of("headline", List.of()),
                com.smart.tutor.execution.ExecutionExplanation.of(List.of()),
                new com.smart.tutor.execution.ExecutionValidation(true, List.of(), 0),
                10, LocalDateTime.now());
    }

    @Test
    void generateReturns201WithMappedDto() throws Exception {
        ExecutionDTO dto = new ExecutionDTO(
                "exec-1", "plan-1", 10L, 20L, List.of(), List.of(), 0.8, true, 1.0,
                true, List.of(), "headline", List.of(), 10, LocalDateTime.now());

        when(executionPlanService.generate(any(PlanningBlueprint.class))).thenReturn(samplePlan());
        when(mapper.toDto(any(ExecutionPlan.class))).thenReturn(dto);

        mockMvc.perform(post("/api/v1/execution/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.executionPlanId").value("exec-1"))
                .andExpect(jsonPath("$.studentId").value(10));
    }

    @Test
    void generateRejectsBlankBlueprintId() throws Exception {
        ExecutionGenerateRequest invalid = new ExecutionGenerateRequest(
                "", 10L, 20L, "strategy-1", "VISUAL_LEARNING",
                0.8, 0.8, 1.0,
                List.of(new ExecutionGenerateRequest.StepView(1, "INTRODUCTION", "Introduce Concept", "desc")),
                "GENTLE", null, null, null, "headline", List.of(), LocalDateTime.now());

        mockMvc.perform(post("/api/v1/execution/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void generateRejectsEmptyTeachingFlow() throws Exception {
        ExecutionGenerateRequest invalid = new ExecutionGenerateRequest(
                "plan-1", 10L, 20L, "strategy-1", "VISUAL_LEARNING",
                0.8, 0.8, 1.0,
                List.of(),
                "GENTLE", null, null, null, "headline", List.of(), LocalDateTime.now());

        mockMvc.perform(post("/api/v1/execution/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(historyService.forStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/execution/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(metrics.snapshot())
                .thenReturn(new ExecutionMetrics.ExecutionMetricsSnapshot(1, 0, 0.8, 1, 0));

        mockMvc.perform(get("/api/v1/execution/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPlansGenerated").value(1));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(historyService.statistics()).thenReturn(ExecutionStatistics.empty());

        mockMvc.perform(get("/api/v1/execution/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPlans").value(0));
    }

    @Test
    void auditWithoutParamsReturnsRecent() throws Exception {
        when(auditService.recent()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/execution/audit"))
                .andExpect(status().isOk());
    }

    @Test
    void auditWithStudentIdParamReturnsFilteredList() throws Exception {
        when(auditService.forStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/execution/audit").param("studentId", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void auditWithSessionIdParamReturnsFilteredList() throws Exception {
        when(auditService.forSession(20L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/execution/audit").param("sessionId", "20"))
                .andExpect(status().isOk());
    }
}
