package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningPathHistory;
import com.smart.tutor.learningpath.LearningPathMapper;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.learningpath.LearningPathStatistics;
import com.smart.tutor.learningpath.LearningPathStatisticsService;
import com.smart.tutor.learningpath.LearningRoadmap;
import com.smart.tutor.learningpath.RoadmapSummary;
import com.smart.tutor.learningpath.dto.LearningPathDTO;
import com.smart.tutor.learningpath.dto.LearningPathGenerateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LearningPathControllerTest {

    @Mock
    private GoalLearningPathService goalLearningPathService;

    @Mock
    private LearningPathMapper mapper;

    @Mock
    private LearningPathStatisticsService statisticsService;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc(LearningPathController controller) {
        return MockMvcBuilders.standaloneSetup(controller).build();
    }

    private LearningPathResult result() {
        RoadmapSummary roadmapSummary = RoadmapSummary.of("headline", List.of());
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), roadmapSummary);
        com.smart.tutor.learningpath.LearningPathSummary summary =
                com.smart.tutor.learningpath.LearningPathSummary.of("headline", List.of());
        return LearningPathResult.of("learning-path-1", 1L, List.of(), roadmap, List.of(), List.of(), List.of(),
                LocalDate.now().plusDays(7), summary);
    }

    private LearningPathDTO dto() {
        return new LearningPathDTO("learning-path-1", 1L, List.of(),
                LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline", List.of())), List.of(),
                List.of(), List.of(), LocalDate.now().plusDays(7), "headline", List.of(), LocalDateTime.now());
    }

    @Test
    void generateDelegatesToServiceAndMapsToDto() throws Exception {
        LearningPathController controller = new LearningPathController(goalLearningPathService, mapper,
                statisticsService);
        when(goalLearningPathService.generate(1L)).thenReturn(result());
        when(mapper.toDto(any(LearningPathResult.class))).thenReturn(dto());

        mockMvc(controller)
                .perform(post("/api/v1/learning-path/generate")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new LearningPathGenerateRequest(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.learningPathId").value("learning-path-1"));
    }

    @Test
    void studentDelegatesToServicePreviewAndMapsToDto() throws Exception {
        LearningPathController controller = new LearningPathController(goalLearningPathService, mapper,
                statisticsService);
        when(goalLearningPathService.preview(1L)).thenReturn(result());
        when(mapper.toDto(any(LearningPathResult.class))).thenReturn(dto());

        mockMvc(controller)
                .perform(get("/api/v1/learning-path/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.learningPathId").value("learning-path-1"));
    }

    @Test
    void historyDelegatesToServiceHistoryForStudent() throws Exception {
        LearningPathController controller = new LearningPathController(goalLearningPathService, mapper,
                statisticsService);
        when(goalLearningPathService.historyForStudent(1L)).thenReturn(List.of(new LearningPathHistory()));

        mockMvc(controller)
                .perform(get("/api/v1/learning-path/history/1"))
                .andExpect(status().isOk());
    }

    @Test
    void statisticsDelegatesToStatisticsService() throws Exception {
        LearningPathController controller = new LearningPathController(goalLearningPathService, mapper,
                statisticsService);
        when(statisticsService.compute()).thenReturn(LearningPathStatistics.empty());

        mockMvc(controller)
                .perform(get("/api/v1/learning-path/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPathsGenerated").value(0));
    }
}
