package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.lesson.LessonContent;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.lesson.LessonDeliveryService;
import com.smart.tutor.lesson.LessonExplanation;
import com.smart.tutor.lesson.LessonMapper;
import com.smart.tutor.lesson.LessonMetrics;
import com.smart.tutor.lesson.LessonModule;
import com.smart.tutor.lesson.LessonStatistics;
import com.smart.tutor.lesson.dto.LessonDTO;
import com.smart.tutor.lesson.dto.LessonNextRequest;
import com.smart.tutor.lesson.dto.LessonRenderRequest;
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
 * Integration test for {@link LessonController} (Chapter 10C -- Lesson Delivery Engine,
 * "Integration Tests" category from the chapter brief's TESTING section), exercising each of the
 * five endpoints named in the chapter brief's GENERATE APIs section through a real Spring MVC
 * dispatch and JSON round trip rather than direct method calls (see {@code LessonControllerTest}
 * for the pure-Mockito unit-test counterpart). Every service collaborator is still a {@code
 * @MockBean} -- this test's purpose is validating the HTTP layer (routing, status codes, request
 * validation, JSON shape), not re-testing service logic already covered elsewhere in this batch.
 * Mirrors {@code ConversationControllerIT} in Chapter 10B.
 */
@WebMvcTest(LessonController.class)
class LessonControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LessonDeliveryService lessonDeliveryService;

    @MockBean
    private LessonMapper mapper;

    @MockBean
    private TutorSessionService tutorSessionService;

    private TutorSession session() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "INTRODUCTION", "OPENING", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private LessonContent lessonContent() {
        LessonModule module = new LessonModule("objective", LessonExplanation.empty(), List.of(),
                List.of(), List.of(), "practice", 5, "STANDARD", "outcome");
        return LessonContent.of("lesson-tutor-1-1", LessonType.CONCEPT_INTRODUCTION, 1, module, 10L, 20L);
    }

    private LessonDTO dto() {
        return new LessonDTO("lesson-tutor-1-1", 10L, 20L, "CONCEPT_INTRODUCTION", 1, "objective",
                "explanation", List.of(), List.of(), List.of(), "practice", 5, "STANDARD", "outcome",
                LocalDateTime.now());
    }

    @Test
    void renderReturns200WithMappedDto() throws Exception {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(lessonDeliveryService.render(any(TutorSession.class))).thenReturn(lessonContent());
        when(mapper.toDto(any(LessonContent.class))).thenReturn(dto());

        mockMvc.perform(post("/api/v1/lesson/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LessonRenderRequest("tutor-1"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.lessonId").value("lesson-tutor-1-1"))
                .andExpect(jsonPath("$.currentLesson").value("CONCEPT_INTRODUCTION"));
    }

    @Test
    void renderRejectsBlankTutorSessionId() throws Exception {
        mockMvc.perform(post("/api/v1/lesson/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LessonRenderRequest(""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nextReturns200WithMappedDto() throws Exception {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(lessonDeliveryService.next(any(TutorSession.class))).thenReturn(lessonContent());
        when(mapper.toDto(any(LessonContent.class))).thenReturn(dto());

        mockMvc.perform(post("/api/v1/lesson/next")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LessonNextRequest("tutor-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonId").value("lesson-tutor-1-1"));
    }

    @Test
    void nextRejectsBlankTutorSessionId() throws Exception {
        mockMvc.perform(post("/api/v1/lesson/next")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LessonNextRequest(""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(lessonDeliveryService.historyForStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/lesson/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(lessonDeliveryService.metricsSnapshot())
                .thenReturn(new LessonMetrics.LessonMetricsSnapshot(1, 2, 0, 0.0));

        mockMvc.perform(get("/api/v1/lesson/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLessonsStarted").value(1));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(lessonDeliveryService.statistics()).thenReturn(new LessonStatistics(0, 0.0, Map.of()));

        mockMvc.perform(get("/api/v1/lesson/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLessons").value(0));
    }
}
