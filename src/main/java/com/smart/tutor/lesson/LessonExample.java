package com.smart.tutor.lesson;

import java.util.Objects;

/**
 * Lesson Example (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>One entry of the "Examples" field named in both the chapter brief's LESSON CONTENT and
 * OUTPUT sections. {@code codeSnippet} is deliberately nullable -- populated only for lesson
 * types whose worked example is code (see {@link LessonRenderer}'s {@code WORKED_EXAMPLE} /
 * {@code CODE_WALKTHROUGH} handling), {@code null} for a purely descriptive example. Like {@link
 * LessonExplanation}, every field here is placeholder-substituted template text, never generated
 * content -- this class holds no logic of its own.
 */
public record LessonExample(String title, String description, String codeSnippet) {

    public LessonExample {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(description, "description");
    }
}
