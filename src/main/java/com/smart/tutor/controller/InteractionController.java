package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.interaction.InteractionContext;
import com.smart.tutor.interaction.InteractionMapper;
import com.smart.tutor.interaction.InteractionMetrics;
import com.smart.tutor.interaction.InteractionService;
import com.smart.tutor.interaction.InteractionState;
import com.smart.tutor.interaction.InteractionStatistics;
import com.smart.tutor.interaction.StudentAnswer;
import com.smart.tutor.interaction.StudentResponse;
import com.smart.tutor.interaction.dto.InteractionDTO;
import com.smart.tutor.interaction.dto.InteractionEvaluateRequest;
import com.smart.tutor.interaction.dto.InteractionRespondRequest;
import com.smart.tutor.lesson.LessonContent;
import com.smart.tutor.model.InteractionHistory;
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
 * Interaction Controller (Chapter 10D -- Student Interaction Engine).
 *
 * <p>The five endpoints named in the chapter brief's GENERATE APIs section, in the same order:
 * {@code POST /respond}, {@code POST /evaluate}, {@code GET /history/{studentId}}, {@code GET
 * /metrics}, {@code GET /statistics}. Mirrors {@code LessonController}'s division of labor from
 * Chapter 10C -- this class owns request/response mapping only; every actual decision
 * (correctness, scoring, persistence, metrics) lives in {@code StudentInteractionEngine}, {@code
 * InteractionService}, and their collaborators.
 *
 * <p>Both write endpoints accept a {@code tutorSessionId} plus the raw response fields, and
 * resolve the full {@link TutorSession} via {@link TutorSessionService#current(String)} before
 * building the domain {@link StudentAnswer}/{@link StudentResponse} pair and delegating to {@link
 * InteractionService} -- exactly the boundary the chapter brief's INPUT section draws ("Receive
 * ONLY TutorSession, LessonContent, ConversationResponse, StudentResponse, ExecutionStep"). This
 * controller never calls the Prediction Engine, Reasoning Engine, Learning Diagnosis, Strategy
 * Selection, Execution Planning, Memory, or Knowledge Graph, directly or indirectly -- {@link
 * TutorSessionService} is a read-only facade already scoped to exactly that boundary in Chapter
 * 10A, the same one {@link com.smart.tutor.controller.LessonController} and {@link
 * com.smart.tutor.controller.ConversationController} are themselves written against.
 *
 * <p><b>Live interaction state:</b> like {@code LessonController}, this class does not hold its
 * own state; it reads the session's current {@link InteractionState} indirectly by letting {@link
 * InteractionService#respond}/{@link InteractionService#evaluate} manage their own live map (see
 * {@code InteractionService}'s docs) -- this controller only supplies {@link
 * InteractionState#initial()} as the placeholder {@link InteractionContext} needs at the
 * boundary, since {@link InteractionService#coordinate} always re-pairs the incoming context with
 * its own authoritative state before evaluating.
 *
 * <p>{@code GET /history/{studentId}} returns the raw {@link InteractionHistory} entity list, the
 * same choice {@code LessonController#history} and {@code ConversationController#history} make
 * for their own history entities -- no dedicated history DTO is named in the chapter brief's
 * CREATE PACKAGE section.
 */
@RestController
@RequestMapping("/api/v1/interaction")
public class InteractionController {

    private final InteractionService interactionService;
    private final InteractionMapper mapper;
    private final TutorSessionService tutorSessionService;

    public InteractionController(InteractionService interactionService, InteractionMapper mapper,
                                  TutorSessionService tutorSessionService) {
        this.interactionService = interactionService;
        this.mapper = mapper;
        this.tutorSessionService = tutorSessionService;
    }

    @PostMapping("/respond")
    public ResponseEntity<InteractionDTO> respond(@Valid @RequestBody InteractionRespondRequest request) {
        InteractionContext context = toContext(request.tutorSessionId(), request.currentExecutionStep(),
                request.currentLessonType(), request.responseText(), request.skipped(),
                request.responseTimeMillis(), request.attemptNumber(), request.expectedAnswer(),
                request.selfReportedConfidence());
        return ResponseEntity.ok(mapper.toDto(interactionService.respond(context)));
    }

    @PostMapping("/evaluate")
    public ResponseEntity<InteractionDTO> evaluate(@Valid @RequestBody InteractionEvaluateRequest request) {
        InteractionContext context = toContext(request.tutorSessionId(), request.currentExecutionStep(),
                request.currentLessonType(), request.responseText(), request.skipped(),
                request.responseTimeMillis(), request.attemptNumber(), request.expectedAnswer(),
                request.selfReportedConfidence());
        return ResponseEntity.ok(mapper.toDto(interactionService.evaluate(context)));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<InteractionHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(interactionService.historyForStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<InteractionMetrics.InteractionMetricsSnapshot> metrics() {
        return ResponseEntity.ok(interactionService.metricsSnapshot());
    }

    @GetMapping("/statistics")
    public ResponseEntity<InteractionStatistics> statistics() {
        return ResponseEntity.ok(interactionService.statistics());
    }

    /**
     * Resolves {@code tutorSessionId} to a {@link TutorSession}, builds the domain {@link
     * StudentAnswer}/{@link StudentResponse} pair from the remaining request fields, and hands
     * the whole thing to {@link InteractionContext#from(TutorSession, StudentResponse,
     * InteractionState)} -- the single call site both write endpoints share, mirroring {@code
     * LessonController}'s and {@code ConversationController}'s own habit of resolving the session
     * once per handler before delegating.
     */
    private InteractionContext toContext(String tutorSessionId, int currentExecutionStep,
                                          String currentLessonType, String responseText, boolean skipped,
                                          long responseTimeMillis, int attemptNumber, String expectedAnswer,
                                          Double selfReportedConfidence) {
        TutorSession session = tutorSessionService.current(tutorSessionId);

        StudentAnswer answer = skipped
                ? StudentAnswer.skippedAnswer()
                : StudentAnswer.of(responseText == null ? "" : responseText, selfReportedConfidence);

        StudentResponse response = StudentResponse.of(
                tutorSessionId,
                currentExecutionStep,
                LessonContent.LessonType.valueOf(currentLessonType),
                answer,
                responseTimeMillis,
                attemptNumber,
                expectedAnswer);

        return InteractionContext.from(session, response, InteractionState.initial());
    }
}
