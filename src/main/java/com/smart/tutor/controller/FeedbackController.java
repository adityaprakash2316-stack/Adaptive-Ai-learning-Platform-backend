package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackMapper;
import com.smart.tutor.feedback.FeedbackMetrics;
import com.smart.tutor.feedback.FeedbackService;
import com.smart.tutor.feedback.FeedbackStatistics;
import com.smart.tutor.feedback.ReflectionContext;
import com.smart.tutor.feedback.dto.FeedbackDTO;
import com.smart.tutor.feedback.dto.FeedbackGenerateRequest;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.lesson.LessonContent;
import com.smart.tutor.model.FeedbackHistory;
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
 * Feedback Controller (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>The four endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /generate}, {@code GET /history/{studentId}}, {@code GET /metrics}, {@code GET
 * /statistics}. Mirrors {@code InteractionController}'s division of labor from Chapter 10D --
 * this class owns request/response mapping only; every actual decision (reflection, feedback
 * content, confidence, persistence, metrics) lives in {@code FeedbackEngine}, {@code
 * FeedbackService}, and their collaborators.
 *
 * <p>Unlike {@code InteractionController}, this controller does not resolve a {@code
 * TutorSession} via {@code TutorSessionService} -- see {@link FeedbackGenerateRequest}'s own
 * class-level docs on why a {@link ReflectionContext} is built directly from request fields here
 * rather than through {@code ReflectionContext#from}. This controller never calls the Prediction
 * Engine, Reasoning Engine, Learning Diagnosis, Strategy Selection, Execution Planning, Memory,
 * or Knowledge Graph, directly or indirectly.
 *
 * <p>{@code GET /history/{studentId}} returns the raw {@link FeedbackHistory} entity list, the
 * same choice {@code InteractionController#history} makes for its own history entity -- no
 * dedicated history DTO is named in the chapter brief's CREATE PACKAGE section.
 */
@RestController
@RequestMapping("/api/v1/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final FeedbackMapper mapper;

    public FeedbackController(FeedbackService feedbackService, FeedbackMapper mapper) {
        this.feedbackService = feedbackService;
        this.mapper = mapper;
    }

    @PostMapping("/generate")
    public ResponseEntity<FeedbackDTO> generate(@Valid @RequestBody FeedbackGenerateRequest request) {
        ReflectionContext context = toContext(request);
        return ResponseEntity.ok(mapper.toDto(feedbackService.generate(context)));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<FeedbackHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(feedbackService.historyForStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<FeedbackMetrics.FeedbackMetricsSnapshot> metrics() {
        return ResponseEntity.ok(feedbackService.metricsSnapshot());
    }

    @GetMapping("/statistics")
    public ResponseEntity<FeedbackStatistics> statistics() {
        return ResponseEntity.ok(feedbackService.statistics());
    }

    /**
     * Builds a {@link ReflectionContext} directly off {@code request}'s already-evaluated
     * fields, via {@link ReflectionContext}'s canonical constructor -- the single call site this
     * controller's one write endpoint uses, mirroring {@code InteractionController#toContext}'s
     * own single-call-site role in Chapter 10D.
     */
    private ReflectionContext toContext(FeedbackGenerateRequest request) {
        InteractionConfidence.Source source = InteractionConfidence.Source.valueOf(request.confidenceSource());
        InteractionConfidence confidence = source == InteractionConfidence.Source.SELF_REPORTED
                ? InteractionConfidence.selfReported(request.confidenceValue())
                : InteractionConfidence.inferred(request.confidenceValue());

        LessonContent.LessonType currentLesson = request.currentLessonType() == null
                ? null
                : LessonContent.LessonType.valueOf(request.currentLessonType());

        com.smart.tutor.interaction.InteractionSummary interactionSummary = request.summaryKeyObservation() == null
                ? com.smart.tutor.interaction.InteractionSummary.of(request.summaryHeadline())
                : com.smart.tutor.interaction.InteractionSummary.of(request.summaryHeadline(),
                        request.summaryKeyObservation());

        return new ReflectionContext(
                request.tutorSessionId(),
                request.studentId(),
                request.sessionId(),
                request.interactionId(),
                InteractionScore.of(request.interactionScore()),
                InteractionScore.of(request.accuracy()),
                confidence,
                InteractionScore.of(request.engagement()),
                InteractionScore.of(request.participation()),
                InteractionScore.of(request.completionScore()),
                InteractionEvaluation.CorrectnessLevel.valueOf(request.correctness()),
                interactionSummary,
                request.currentExecutionStep(),
                request.totalSteps(),
                currentLesson,
                request.lessonId(),
                null,
                TutorStatus.valueOf(request.tutorStatus()),
                request.checkpoint(),
                request.blockingCheckpoint(),
                request.responsesRecorded());
    }
}
