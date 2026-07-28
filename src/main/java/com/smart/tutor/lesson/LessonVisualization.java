package com.smart.tutor.lesson;

import java.util.Objects;

/**
 * Lesson Visualization (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>The "Visual Assets" / "Visual Content" field named in the chapter brief's LESSON CONTENT and
 * OUTPUT sections -- a reference to a diagram, chart, or illustration, never the asset bytes
 * themselves. {@code assetType} is a free-form label ({@code "diagram"}, {@code "chart"}, {@code
 * "illustration"}) rather than a closed enum, since the brief does not enumerate a fixed visual
 * taxonomy the way it does for {@link LessonContent.LessonType}. {@code assetReference} is a URL
 * or template-resolved identifier {@link LessonRenderer} substitutes in, never fetched or
 * rendered by this class itself.
 */
public record LessonVisualization(String assetType, String description, String assetReference) {

    public LessonVisualization {
        Objects.requireNonNull(assetType, "assetType");
        Objects.requireNonNull(description, "description");
    }
}
