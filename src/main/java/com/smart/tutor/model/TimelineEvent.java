package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Timeline Event Entity (Phase 2, Priority 3).
 *
 * The single entity behind the Timeline Engine -- deliberately no
 * separate "BehaviorTimeline" entity. A behavior timeline for a student
 * IS just "every TimelineEvent for that studentId, ordered by
 * timestamp"; a second entity/table for that would only duplicate rows
 * that already exist here for no query TimelineRepository can't already
 * answer with a WHERE clause. Keeping one entity also means there is one
 * place (TimelineService) that decides what counts as a milestone.
 *
 * Not every StudentBehavior row becomes a TimelineEvent -- that table
 * already captures every micro-interaction for training data. This one
 * is deliberately sparse and human-facing: mastery milestones, path
 * changes, quiz/report completions, and notable behavior-analyzer flags
 * (e.g. a student getting stuck), the things in the "students love
 * seeing progress, teachers love seeing history" example.
 */
@Entity
@Table(name = "timeline_events", indexes = {
        @Index(name = "idx_timeline_student", columnList = "student_id"),
        @Index(name = "idx_timeline_session", columnList = "session_id")
})
public class TimelineEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId; // null for student-wide events (e.g. report generated)

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(name = "event_type", nullable = false)
    private String eventType; // e.g. MASTERY_ACHIEVED, LEARNING_PATH_CHANGED, QUIZ_COMPLETED, REPORT_GENERATED, BEHAVIOR_FLAGGED

    @Column(nullable = false)
    private String title; // short, human-facing, e.g. "Mastered Graphs"

    @Column(length = 1000)
    private String description; // one or two sentences of context

    private String concept; // concept name snapshot, null when the event isn't concept-scoped

    private String difficulty; // EASY/MEDIUM/HARD snapshot, null when not applicable

    private Double confidence; // 0.0-1.0, the AI/analyzer confidence behind this event, where applicable

    private String icon; // frontend hint, e.g. "trophy", "hint", "path", "report", "alert"

    private String color; // frontend hint, e.g. "green", "amber", "blue", "red"

    @Column(length = 1000)
    private String metadata; // JSON-encoded free-form extra context, kept small and optional

    public TimelineEvent() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getConcept() { return concept; }
    public void setConcept(String concept) { this.concept = concept; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
}
