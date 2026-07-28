package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.conversation.ConversationMapper;
import com.smart.tutor.conversation.ConversationMetrics;
import com.smart.tutor.conversation.ConversationRequest;
import com.smart.tutor.conversation.ConversationResponse;
import com.smart.tutor.conversation.ConversationService;
import com.smart.tutor.conversation.ConversationStatistics;
import com.smart.tutor.conversation.dto.ConversationDTO;
import com.smart.tutor.conversation.dto.ConversationReplyRequest;
import com.smart.tutor.conversation.dto.ConversationSendRequest;
import com.smart.tutor.model.ConversationHistory;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Conversation Controller (Chapter 10B -- Conversation Engine).
 *
 * <p>The five endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /send}, {@code POST /reply}, {@code GET /history/{studentId}}, {@code GET
 * /metrics}, {@code GET /statistics}. Mirrors {@code TutorController}'s division of labor from
 * Chapter 10A -- this class owns request/response mapping only; every actual decision (dialogue
 * flow, persistence, metrics) lives in {@code ConversationEngine}, {@code ConversationService},
 * and their collaborators.
 *
 * <p>Both write endpoints accept only a {@code tutorSessionId} (plus, for {@code /reply}, the
 * student's message) and resolve the full {@link TutorSession} via {@link
 * TutorSessionService#current(String)} before delegating to {@link ConversationService} --
 * exactly the boundary the chapter brief's INPUT section draws ("receive ONLY TutorSession,
 * TutorContext, ExecutionStep, Current Tutor State"). This controller never calls the Prediction
 * Engine, Reasoning Engine, Learning Diagnosis, Strategy Selection, Execution Planning, Memory, or
 * Knowledge Graph, directly or indirectly -- {@link TutorSessionService} is a read-only facade
 * already scoped to exactly that boundary in Chapter 10A.
 *
 * <p>{@code GET /history/{studentId}} returns the raw {@link ConversationHistory} entity list,
 * the same choice {@code TutorController#history} makes for {@code TutorHistory} -- no dedicated
 * history DTO is named in the chapter brief's CREATE PACKAGE section.
 */
@RestController
@RequestMapping("/api/v1/conversation")
public class ConversationController {

    private final ConversationService conversationService;
    private final ConversationMapper mapper;
    private final TutorSessionService tutorSessionService;

    public ConversationController(ConversationService conversationService,
                                   ConversationMapper mapper,
                                   TutorSessionService tutorSessionService) {
        this.conversationService = conversationService;
        this.mapper = mapper;
        this.tutorSessionService = tutorSessionService;
    }

    @PostMapping("/send")
    public ResponseEntity<ConversationDTO> send(@Valid @RequestBody ConversationSendRequest request) {
        TutorSession session = tutorSessionService.current(request.tutorSessionId());
        ConversationResponse response = conversationService.send(session);
        return ResponseEntity.ok(mapper.toDto(response));
    }

    @PostMapping("/reply")
    public ResponseEntity<ConversationDTO> reply(@Valid @RequestBody ConversationReplyRequest request) {
        TutorSession session = tutorSessionService.current(request.tutorSessionId());
        ConversationRequest domainRequest = ConversationRequest.forReply(
                session.tutorSessionId(), session.studentId(), session.sessionId(), request.studentMessage());
        ConversationResponse response = conversationService.reply(session, domainRequest);
        return ResponseEntity.ok(mapper.toDto(response));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<ConversationHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(conversationService.historyForStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<ConversationMetrics.ConversationMetricsSnapshot> metrics() {
        return ResponseEntity.ok(conversationService.metricsSnapshot());
    }

    @GetMapping("/statistics")
    public ResponseEntity<ConversationStatistics> statistics() {
        return ResponseEntity.ok(conversationService.statistics());
    }
}
