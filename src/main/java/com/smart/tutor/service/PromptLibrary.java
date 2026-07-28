package com.smart.tutor.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prompt Library (Phase 1, item 5).
 *
 * No prompt text lives inside Java source anymore -- every default system
 * prompt is a .md file under resources/prompts/. This class is the only
 * thing that reads those files, and it caches them after first load (they
 * never change at runtime; a code deploy is required to edit the file,
 * which is exactly the boundary PromptTemplateService's DB-backed
 * versioning exists to let you skip in production).
 *
 * Precedence for any given prompt name, enforced by callers
 * (PromptBuilderService, QuizPromptBuilderService, and each agent that
 * previously inlined its prompt):
 *   1. Active PromptVersion row in the DB (PromptTemplateService)
 *   2. This file-based default (PromptLibrary)
 */
@Component
public class PromptLibrary {

    private static final String BASE_PATH = "classpath:prompts/";

    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    /**
     * @param templateName file name without extension, e.g. "hint_verification_system"
     *                      for resources/prompts/hint_verification_system.md
     */
    public String get(String templateName) {
        return cache.computeIfAbsent(templateName, this::load);
    }

    private String load(String templateName) {
        Resource resource = resolver.getResource(BASE_PATH + templateName + ".md");
        try (var stream = resource.getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Missing prompt template: " + templateName + " (expected resources/prompts/" + templateName + ".md)", e);
        }
    }
}
