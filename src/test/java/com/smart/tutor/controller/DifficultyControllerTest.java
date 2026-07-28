package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyConfidence;
import com.smart.tutor.difficulty.DifficultyHistory;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyMapper;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.difficulty.DifficultyScore;
import com.smart.tutor.difficulty.DifficultyStatistics;
import com.smart.tutor.difficulty.DifficultyStatisticsService;
import com.smart.tutor.difficulty.DifficultySummary;
import com.smart.tutor.difficulty.dto.DifficultyDTO;
import com.smart.tutor.difficulty.dto.DifficultyEvaluateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DifficultyControllerTest {

    @Mock
    private DifficultyAdaptationService difficultyAdaptationService;

    @Mock
    private DifficultyMapper mapper;

    @Mock
    private DifficultyStatisticsService statisticsService;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc(DifficultyController controller) {
        return MockMvcBuilders.standaloneSetup(controller).build();
    }

    private DifficultyProfile profile() {
        DifficultySummary summary = DifficultySummary.of("headline", List.of());
        return DifficultyProfile.of("difficulty-1", 1L, DifficultyLevel.MODERATE, DifficultyScore.of(0.5),
                DifficultyConfidence.of(0.5), "explanation", List.of(), summary);
    }

    private DifficultyDTO dto() {
        return new DifficultyDTO("difficulty-1", 1L, DifficultyLevel.MODERATE, 0.5, DifficultyScore.Band.MEDIUM,
                0.5, DifficultyConfidence.Band.MEDIUM, "explanation", List.of(), "headline", List.of(),
                LocalDateTime.now());
    }

    @Test
    void evaluateDelegatesToServiceAndMapsToDto() throws Exception {
        DifficultyController controller = new DifficultyController(difficultyAdaptationService, mapper,
                statisticsService);
        when(difficultyAdaptationService.evaluate(1L)).thenReturn(profile());
        when(mapper.toDto(any(DifficultyProfile.class))).thenReturn(dto());

        mockMvc(controller)
                .perform(post("/api/v1/difficulty/evaluate")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new DifficultyEvaluateRequest(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.difficultyId").value("difficulty-1"));
    }

    @Test
    void studentDelegatesToServicePreviewAndMapsToDto() throws Exception {
        DifficultyController controller = new DifficultyController(difficultyAdaptationService, mapper,
                statisticsService);
        when(difficultyAdaptationService.preview(1L)).thenReturn(profile());
        when(mapper.toDto(any(DifficultyProfile.class))).thenReturn(dto());

        mockMvc(controller)
                .perform(get("/api/v1/difficulty/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.difficultyId").value("difficulty-1"));
    }

    @Test
    void historyDelegatesToServiceHistoryForStudent() throws Exception {
        DifficultyController controller = new DifficultyController(difficultyAdaptationService, mapper,
                statisticsService);
        when(difficultyAdaptationService.historyForStudent(1L)).thenReturn(List.of(new DifficultyHistory()));

        mockMvc(controller)
                .perform(get("/api/v1/difficulty/history/1"))
                .andExpect(status().isOk());
    }

    @Test
    void statisticsDelegatesToStatisticsService() throws Exception {
        DifficultyController controller = new DifficultyController(difficultyAdaptationService, mapper,
                statisticsService);
        when(statisticsService.compute()).thenReturn(DifficultyStatistics.empty());

        mockMvc(controller)
                .perform(get("/api/v1/difficulty/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProfilesGenerated").value(0));
    }
}
