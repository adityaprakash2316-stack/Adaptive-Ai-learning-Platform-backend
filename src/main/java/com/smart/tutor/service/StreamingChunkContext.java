package com.smart.tutor.service;

/**
 * Optional side-channel for live token delivery during a Groq call, used
 * only by TutoringController#respondStreaming. Deliberately NOT part of the
 * LlmGateway interface or GroqClient's return contract -- every existing
 * caller (AgentOrchestrator, HintGeneratorAgent, VerificationAgent,
 * LearnAnyTopicService, SemesterLearningService, DocumentUploadService, ...)
 * keeps calling the exact same blocking methods and gets the exact same
 * final parsed result, completely unaware this exists.
 *
 * How it's used: TutoringController#respondStreaming registers a sink on
 * the current thread before calling the ordinary
 * TutoringService#handleStudentTurn -- the same method /message uses,
 * completely unmodified. GroqClient checks for a registered sink and, if
 * present, streams the raw HTTP response and forwards decoded characters of
 * the JSON response's "hint" field as they arrive, while still returning
 * the complete raw text at the end exactly as the non-streaming call would.
 * This is what makes streaming a real reduction in time-to-first-word
 * rather than an artificial replay of an already-complete response: the
 * SAME single LLM call powers both the live preview and the final,
 * confidence-gated, state-changing result -- there's no second call and no
 * duplicated business logic.
 *
 * onReset() fires each time a NEW callGroq() invocation starts on this
 * thread (including AgentOrchestrator's built-in retry-on-low-confidence)
 * so the client knows to clear whatever partial text it showed from a
 * previous attempt and start the visible stream over, rather than
 * concatenating an unrelated retry's text onto the first attempt's.
 */
public final class StreamingChunkContext {

    public interface Sink {
        void onDelta(String text);
        void onReset();
    }

    private static final ThreadLocal<Sink> CURRENT = new ThreadLocal<>();

    private StreamingChunkContext() {}

    public static void set(Sink sink) {
        CURRENT.set(sink);
    }

    public static Sink get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}