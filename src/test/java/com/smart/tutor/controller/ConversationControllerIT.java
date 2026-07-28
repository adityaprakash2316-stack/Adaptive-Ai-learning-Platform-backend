package com.smart.tutor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.conversation.ConversationMapper;
import com.smart.tutor.conversation.ConversationMetrics;
import com.smart.tutor.conversation.ConversationRequest;
import com.smart.tutor.conversation.ConversationResponse;
import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import com.smart.tutor.conversation.ConversationService;
import com.smart.tutor.conversation.ConversationState;
import com.smart.tutor.conversation.ConversationStatistics;
import com.smart.tutor.conversation.dto.ConversationDTO;
import com.smart.tutor.conversation.dto.ConversationReplyRequest;
import com.smart.tutor.conversation.dto.ConversationSendRequest;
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
 * Integration test for {@link ConversationController}, exercising each of the five endpoints named
 * in the chapter brief's GENERATE APIs section through a real Spring MVC dispatch and JSON round
 * trip rather than direct method calls (see {@code ConversationControllerTest} for the
 * pure-Mockito unit-test counterpart). Every service collaborator is still a {@code @MockBean} --
 * this test's purpose is validating the HTTP layer (routing, status codes, request validation,
 * JSON shape), not re-testing service logic already covered elsewhere in this batch. Mirrors
 * {@code TutorControllerIT} in Chapter 10A.
 */
@WebMvcTest(ConversationController.class)
class ConversationControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ConversationService conversationService;

    @MockBean
    private ConversationMapper mapper;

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

    private ConversationResponse response() {
        return ConversationResponse.of("conv-tutor-1", "Hi!", ConversationMessageType.GREETING,
                ConversationState.ConversationPhase.ACTIVE, 1, "Say hello.", 10L, 20L);
    }

    private ConversationDTO dto() {
        return new ConversationDTO("conv-tutor-1", 10L, 20L, "Hi!", "GREETING", "ACTIVE", 1,
                "Say hello.", LocalDateTime.now());
    }

    @Test
    void sendReturns200WithMappedDto() throws Exception {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(conversationService.send(any(TutorSession.class))).thenReturn(response());
        when(mapper.toDto(any(ConversationResponse.class))).thenReturn(dto());

        mockMvc.perform(post("/api/v1/conversation/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConversationSendRequest("tutor-1"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.conversationId").value("conv-tutor-1"))
                .andExpect(jsonPath("$.messageType").value("GREETING"));
    }

    @Test
    void sendRejectsBlankTutorSessionId() throws Exception {
        mockMvc.perform(post("/api/v1/conversation/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConversationSendRequest(""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void replyReturns200WithMappedDto() throws Exception {
        when(tutorSessionService.current("tutor-1")).thenReturn(session());
        when(conversationService.reply(any(TutorSession.class), any(ConversationRequest.class)))
                .thenReturn(response());
        when(mapper.toDto(any(ConversationResponse.class))).thenReturn(dto());

        mockMvc.perform(post("/api/v1/conversation/reply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ConversationReplyRequest("tutor-1", "I think it's B"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value("conv-tutor-1"));
    }

    @Test
    void replyRejectsBlankStudentMessage() throws Exception {
        mockMvc.perform(post("/api/v1/conversation/reply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ConversationReplyRequest("tutor-1", ""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyReturnsOkWithList() throws Exception {
        when(conversationService.historyForStudent(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/conversation/history/10"))
                .andExpect(status().isOk());
    }

    @Test
    void metricsReturnsOk() throws Exception {
        when(conversationService.metricsSnapshot())
                .thenReturn(new ConversationMetrics.ConversationMetricsSnapshot(1, 2, 0, 0.0));

        mockMvc.perform(get("/api/v1/conversation/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalConversationsStarted").value(1));
    }

    @Test
    void statisticsReturnsOk() throws Exception {
        when(conversationService.statistics()).thenReturn(new ConversationStatistics(0, 0.0, Map.of()));

        mockMvc.perform(get("/api/v1/conversation/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalConversations").value(0));
    }
}
