package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Lesson Template (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Durable, editable content source for one {@code LessonContent.LessonType} -- what lets
 * lesson wording and structure be a content change instead of a code change, mirroring {@code
 * ConversationTemplate}'s exact role from Chapter 10B. {@code LessonRenderer} reads the active
 * template row for a given lesson type and substitutes placeholders ({@code {objective}}, {@code
 * {description}}, {@code {expectedOutcome}}) with the structural fields already sitting on {@code
 * LessonStep} -- never with anything derived from reasoning, diagnosis, or strategy selection.
 *
 * <p>{@link #getExplanationText} and {@link #getPracticeInstructionsText} are stored as separate
 * large-object columns (rather than one combined blob) so {@code LessonRenderer} can substitute
 * each into its own {@link com.smart.tutor.lesson.LessonModule} field independently; {@link
 * #getDifficultyLevel} and {@link #getEstimatedDurationMinutes} are plain, non-templated values
 * carried straight through onto {@code LessonModule}.
 *
 * <p>Mutable JPA entity with a no-arg constructor and setters, distinct from the immutable domain
 * records in {@code com.smart.tutor.lesson} -- mirrors {@code ConversationTemplate}'s own entity
 * shape. Placed in {@code com.smart.tutor.model} (with its repository implied alongside every
 * other JPA entity in this codebase) rather than the flat {@code lesson/} layout the chapter
 * brief's CREATE PACKAGE section lists -- the same deliberate, documented deviation Chapter 10B's
 * own implementation made for {@code ConversationTemplate}.
 */
@Entity
@Table(name = "lesson_template")
public class LessonTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lesson_type", nullable = false)
    private String lessonType;

    @Column(name = "template_key", nullable = false)
    private String templateKey;

    @Lob
    @Column(
            name = "explanation_text",
            nullable = false,
            columnDefinition = "LONGTEXT"
    )
    private String explanationText;

    @Lob
    @Column(
            name = "practice_instructions_text",
            nullable = false,
            columnDefinition = "LONGTEXT"
    )
    private String practiceInstructionsText;

    @Column(name = "difficulty_level", nullable = false)
    private String difficultyLevel;

    @Column(name = "estimated_duration_minutes", nullable = false)
    private int estimatedDurationMinutes;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public LessonTemplate() {
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLessonType() {
        return lessonType;
    }

    public void setLessonType(String lessonType) {
        this.lessonType = lessonType;
    }

    public String getTemplateKey() {
        return templateKey;
    }

    public void setTemplateKey(String templateKey) {
        this.templateKey = templateKey;
    }

    public String getExplanationText() {
        return explanationText;
    }

    public void setExplanationText(String explanationText) {
        this.explanationText = explanationText;
    }

    public String getPracticeInstructionsText() {
        return practiceInstructionsText;
    }

    public void setPracticeInstructionsText(String practiceInstructionsText) {
        this.practiceInstructionsText = practiceInstructionsText;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public int getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }

    public void setEstimatedDurationMinutes(int estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}