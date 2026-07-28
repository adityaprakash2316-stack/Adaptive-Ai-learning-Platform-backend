package com.smart.tutor.service.agent;

/**
 * Every specialized AI agent (hint generation, verification, feedback,
 * quiz generation, interview questions, ...) implements this. Each agent
 * owns exactly one responsibility: its own prompt, its own input/output
 * types. Adding a new agent never requires touching an existing one.
 */
public interface AiAgent<TInput, TOutput> {
    TOutput run(TInput input);
}
