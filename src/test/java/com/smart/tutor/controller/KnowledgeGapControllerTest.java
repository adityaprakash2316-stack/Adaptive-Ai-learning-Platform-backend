package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapHistory;
import com.smart.tutor.knowledgegap.KnowledgeGapMapper;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.knowledgegap.KnowledgeGapStatistics;
import com.smart.tutor.knowledgegap.KnowledgeGapStatisticsService;
import com.smart.tutor.knowledgegap.KnowledgeGapSummary;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDetectRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapControllerTest {

    @Mock
    private KnowledgeGapService knowledgeGapService;

    @Mock
    private KnowledgeGapMapper mapper;

    @Mock
    private KnowledgeGapStatisticsService statisticsService;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc(KnowledgeGapController controller) {
        return MockMvcBuilders.standaloneSetup(controller).build();
    }

    private KnowledgeGapReport report() {
        return KnowledgeGapReport.of("gap-1", 1L, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5), List.of(),
                KnowledgeGapSummary.of("headline", List.of()));
    }

    private KnowledgeGapDTO dto() {
        return new KnowledgeGapDTO("gap-1", 1L, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), 0.5, KnowledgeGapScore.Band.MEDIUM, 0.5, KnowledgeGapConfidence.Band.MEDIUM, List.of(),
                "headline", List.of(), LocalDateTime.now());
    }

    @Test
    void detectDelegatesToServiceAndMapsToDto() throws Exception {
        KnowledgeGapController controller = new KnowledgeGapController(knowledgeGapService, mapper, statisticsService);
        when(knowledgeGapService.detect(1L)).thenReturn(report());
        when(mapper.toDto(any(KnowledgeGapReport.class))).thenReturn(dto());

        mockMvc(controller)
                .perform(post("/api/v1/knowledge-gap/detect")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new KnowledgeGapDetectRequest(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gapId").value("gap-1"));
    }

    @Test
    void studentDelegatesToServicePreviewAndMapsToDto() throws Exception {
        KnowledgeGapController controller = new KnowledgeGapController(knowledgeGapService, mapper, statisticsService);
        when(knowledgeGapService.preview(1L)).thenReturn(report());
        when(mapper.toDto(any(KnowledgeGapReport.class))).thenReturn(dto());

        mockMvc(controller)
                .perform(get("/api/v1/knowledge-gap/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gapId").value("gap-1"));
    }

    @Test
    void historyDelegatesToServiceHistoryForStudent() throws Exception {
        KnowledgeGapController controller = new KnowledgeGapController(knowledgeGapService, mapper, statisticsService);
        when(knowledgeGapService.historyForStudent(1L)).thenReturn(List.of(new KnowledgeGapHistory()));

        mockMvc(controller)
                .perform(get("/api/v1/knowledge-gap/history/1"))
                .andExpect(status().isOk());
    }

    @Test
    void statisticsDelegatesToStatisticsService() throws Exception {
        KnowledgeGapController controller = new KnowledgeGapController(knowledgeGapService, mapper, statisticsService);
        when(statisticsService.compute()).thenReturn(KnowledgeGapStatistics.empty());

        mockMvc(controller)
                .perform(get("/api/v1/knowledge-gap/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReportsGenerated").value(0));
    }
}
