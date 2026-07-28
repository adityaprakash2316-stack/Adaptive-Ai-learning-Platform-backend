package com.smart.tutor.service;

import com.smart.tutor.dto.AiTutorResponse;

/**
 * Everything an agent needs from "a large language model that returns
 * structured JSON" -- nothing Groq-specific in the signature. Agents depend
 * on this interface, never on GroqClient directly, so a different provider
 * (or a router that sends cheap classification-shaped calls to a smaller
 * model) can be swapped in behind it without touching a single agent.
 *
 * GroqClient is the current (and default) implementation.
 */
public interface LlmGateway {

    /**
     * Convenience path for the common case: hint/verification-shaped calls
     * that return AiTutorResponse.
     */
    AiTutorResponse getStructuredTutorResponse(String systemPrompt, String userPrompt);

    /**
     * Generic structured-output call for any agent's own response shape
     * (quiz generation, misconception explanation, analytics narration, ...).
     * Implementations must never throw on a malformed model reply --
     * return the caller-supplied fallback instead, so a bad LLM response
     * can never crash the request.
     */
    <T> T getStructuredResponse(String systemPrompt, String userPrompt, Class<T> responseType, T fallback);
}
