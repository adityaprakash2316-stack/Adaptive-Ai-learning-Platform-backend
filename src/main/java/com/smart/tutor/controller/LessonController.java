package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.lesson.LessonContent;
import com.smart.tutor.lesson.LessonDeliveryService;
import com.smart.tutor.lesson.LessonMapper;
import com.smart.tutor.lesson.LessonMetrics;
import com.smart.tutor.lesson.LessonStatistics;
import com.smart.tutor.lesson.dto.LessonDTO;
import com.smart.tutor.lesson.dto.LessonNextRequest;
import com.smart.tutor.lesson.dto.LessonRenderRequest;
import com.smart.tutor.model.LessonHistory;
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
 * Lesson Controller (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>The five endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /render}, {@code POST /next}, {@code GET /history/{studentId}}, {@code GET
 * /metrics}, {@code GET /statistics}. Mirrors {@code ConversationController}'s division of labor
 * from Chapter 10B -- this class owns request/response mapping only; every actual decision
 * (lesson type, rendering, persistence, metrics) lives in {@code LessonDeliveryEngine}, {@code
 * LessonDeliveryService}, and their collaborators.
 *
 * <p>Both write endpoints accept only a {@code tutorSessionId} and resolve the full {@link
 * TutorSession} via {@link TutorSessionService#current(String)} before delegating to {@link
 * LessonDeliveryService} -- exactly the boundary the chapter brief's INPUT section draws
 * ("receive ONLY TutorSession, ExecutionPlan, ExecutionStep, ConversationContext"). This
 * controller never calls the Prediction Engine, Reasoning Engine, Learning Diagnosis, Strategy
 * Selection, Execution Planning, Memory, or Knowledge Graph, directly or indirectly -- {@link
 * TutorSessionService} is a read-only facade already scoped to exactly that boundary in Chapter
 * 10A.
 *
 * <p>{@code GET /history/{studentId}} returns the raw {@link LessonHistory} entity list, the same
 * choice {@code ConversationController#history} makes for {@code ConversationHistory} -- no
 * dedicated history DTO is named in the chapter brief's CREATE PACKAGE section.
 */
@RestController
@RequestMapping("/api/v1/lesson")
public class LessonController {

    private final LessonDeliveryService lessonDeliveryService;
    private final LessonMapper mapper;
    private final TutorSessionService tutorSessionService;

    public LessonController(LessonDeliveryService lessonDeliveryService,
                             LessonMapper mapper,
                             TutorSessionService tutorSessionService) {
        this.lessonDeliveryService = lessonDeliveryService;
        this.mapper = mapper;
        this.tutorSessionService = tutorSessionService;
    }

    @PostMapping("/render")
    public ResponseEntity<LessonDTO> render(@Valid @RequestBody LessonRenderRequest request) {
        TutorSession session = tutorSessionService.current(request.tutorSessionId());
        LessonContent content = lessonDeliveryService.render(session);
        return ResponseEntity.ok(mapper.toDto(content));
    }

    @PostMapping("/next")
    public ResponseEntity<LessonDTO> next(@Valid @RequestBody LessonNextRequest request) {
        TutorSession session = tutorSessionService.current(request.tutorSessionId());
        LessonContent content = lessonDeliveryService.next(session);
        return ResponseEntity.ok(mapper.toDto(content));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<LessonHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(lessonDeliveryService.historyForStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<LessonMetrics.LessonMetricsSnapshot> metrics() {
        return ResponseEntity.ok(lessonDeliveryService.metricsSnapshot());
    }

    @GetMapping("/statistics")
    public ResponseEntity<LessonStatistics> statistics() {
        return ResponseEntity.ok(lessonDeliveryService.statistics());
    }
}
