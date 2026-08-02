package com.smart.tutor.controller;

import com.smart.tutor.dto.StartSessionRequest;
import com.smart.tutor.dto.TutoringSessionSummary;
import com.smart.tutor.dto.TutoringTurnRequest;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.model.TutoringMessage;
import com.smart.tutor.service.StreamingChunkContext;
import com.smart.tutor.service.TutoringService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/tutoring")
@CrossOrigin(origins = "*") // tighten to the frontend origin in production
public class TutoringController {

    private final TutoringService tutoringService;

    public TutoringController(TutoringService tutoringService) {
        this.tutoringService = tutoringService;
    }

    @PostMapping("/session")
    public TutoringTurnResponse startSession(@Valid @RequestBody StartSessionRequest request) {
        return tutoringService.startSession(request.getStudentId(), request.getConceptId());
    }

    @PostMapping("/message")
    public TutoringTurnResponse respond(@Valid @RequestBody TutoringTurnRequest request) {
        return tutoringService.handleStudentTurn(request.getSessionId(), request.getMessage());
    }

    /** Previous-conversations list for the dashboard / AI tutor sidebar, newest first. */
    @GetMapping("/sessions/{studentId}")
    public List<TutoringSessionSummary> listSessions(@PathVariable Long studentId) {
        return tutoringService.listSessionsForStudent(studentId);
    }

    /** Full transcript for one session -- used to hydrate the chat window on resume. */
    @GetMapping("/session/{sessionId}/messages")
    public List<TutoringMessage> sessionMessages(@PathVariable Long sessionId) {
        return tutoringService.getSessionMessages(sessionId);
    }

    /**
     * Same turn as POST /message, delivered as an SSE stream instead of one
     * response body -- and now genuinely reduces time-to-first-word rather
     * than just pacing out an already-complete response. See
     * StreamingChunkContext's and JsonFieldStreamExtractor's javadocs for
     * how: a sink is registered on this thread before calling the exact
     * same, completely unmodified TutoringService#handleStudentTurn that
     * /message uses. GroqClient detects the sink and switches its one HTTP
     * call to Groq's streaming endpoint, forwarding decoded "hint"
     * characters to the client as they're generated. Every existing
     * business rule keeps running exactly as before, on the exact same
     * single LLM call -- AgentOrchestrator's confidence gate, its
     * retry-on-low-confidence (which now also resets the visible stream via
     * a "reset" event, since a retry's text has nothing to do with the
     * first attempt's partial preview), DecisionEngine's state transitions,
     * mastery updates, event publishing. The `done` event at the end
     * carries the exact same validated TutoringTurnResponse /message would
     * have returned -- if AiResponseValidator rejected the streamed
     * attempt and swapped in the safe fallback hint, `done`'s aiMessage
     * reflects that fallback, and the client is expected to treat `done` as
     * authoritative over whatever partial text was streamed (see
     * aiTutor.mutations.ts's useTutoringMessageStream).
     */
    @PostMapping(value = "/message/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter respondStreaming(@Valid @RequestBody TutoringTurnRequest request) {
        SseEmitter emitter = new SseEmitter(60_000L);
        // Explicit async dispatch rather than an @Async method on this same
        // class: an @Async annotation only takes effect through Spring's
        // proxy, and a same-class call (streamTurn(...) from inside this
        // controller) bypasses that proxy entirely -- it would otherwise run
        // synchronously and block this request until the whole stream
        // finishes, which defeats the point of returning the emitter early.
        CompletableFuture.runAsync(() -> streamTurn(emitter, request));
        return emitter;
    }

    private void streamTurn(SseEmitter emitter, TutoringTurnRequest request) {
        StreamingChunkContext.set(new StreamingChunkContext.Sink() {
            @Override
            public void onDelta(String text) {
                try {
                    emitter.send(SseEmitter.event().name("chunk").data(text));
                } catch (Exception ignored) {
                    // client likely disconnected -- let the outer try/catch's
                    // eventual completeWithError handle cleanup, nothing more
                    // to do for one dropped chunk
                }
            }

            @Override
            public void onReset() {
                try {
                    emitter.send(SseEmitter.event().name("reset").data(""));
                } catch (Exception ignored) {
                    // see onDelta
                }
            }
        });
        try {
            TutoringTurnResponse response = tutoringService.handleStudentTurn(request.getSessionId(), request.getMessage());
            emitter.send(SseEmitter.event().name("done").data(response));
            emitter.complete();
        } catch (Exception e) {
            emitter.completeWithError(e);
        } finally {
            StreamingChunkContext.clear();
        }
    }
}