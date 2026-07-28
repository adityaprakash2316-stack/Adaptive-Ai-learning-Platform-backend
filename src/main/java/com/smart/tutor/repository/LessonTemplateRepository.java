package com.smart.tutor.repository;

import com.smart.tutor.model.LessonTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Lesson Template Repository (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Exposes exactly the query shape {@code LessonRenderer} is written against: the first active
 * template row for a given lesson type, deterministically ordered by {@code id} so a seeded table
 * with multiple active variants for the same type always resolves the same way on repeated
 * calls. Mirrors {@code ConversationTemplateRepository}'s exact pattern from Chapter 10B -- a
 * thin interface with only the finders its one caller needs. Bundled alongside {@link
 * LessonTemplate} as supporting infrastructure, the same way {@code ConversationTemplateRepository}
 * shipped alongside {@code ConversationTemplate} in Chapter 10B without being named directly in
 * that chapter's own CREATE PACKAGE list.
 */
public interface LessonTemplateRepository extends JpaRepository<LessonTemplate, Long> {

    Optional<LessonTemplate> findFirstByLessonTypeAndActiveTrueOrderByIdAsc(String lessonType);

    List<LessonTemplate> findByLessonTypeAndActiveTrue(String lessonType);
}
