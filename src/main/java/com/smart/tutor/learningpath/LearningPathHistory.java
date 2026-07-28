package com.smart.tutor.learningpath;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "learning_path_history")
public class LearningPathHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "learning_path_id", nullable = false, unique = true)
    private String learningPathId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "primary_goal_type", nullable = false)
    private String primaryGoalType;

    @Column(name = "goal_count", nullable = false)
    private int goalCount;

    @Column(name = "milestone_count", nullable = false)
    private int milestoneCount;

    @Lob
    @Column(name = "priority_order_summary", columnDefinition = "LONGTEXT")
    private String priorityOrderSummary;

    @Column(name = "expected_completion_timeline", nullable = false)
    private LocalDate expectedCompletionTimeline;

    @Lob
    @Column(name = "headline", columnDefinition = "LONGTEXT")
    private String headline;

    @Lob
    @Column(name = "highlights_summary", columnDefinition = "LONGTEXT")
    private String highlightsSummary;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LearningPathHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setPriorityOrder(List<String> priorityOrder) {
        this.priorityOrderSummary = priorityOrder == null || priorityOrder.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, priorityOrder);
    }

    public List<String> getPriorityOrder() {
        return splitOrEmpty(priorityOrderSummary);
    }

    public void setHighlights(List<String> highlights) {
        this.highlightsSummary = highlights == null || highlights.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, highlights);
    }

    public List<String> getHighlights() {
        return splitOrEmpty(highlightsSummary);
    }

    private static List<String> splitOrEmpty(String joined) {
        if (joined == null || joined.isBlank()) {
            return List.of();
        }
        return List.of(joined.split(LIST_DELIMITER));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLearningPathId() {
        return learningPathId;
    }

    public void setLearningPathId(String learningPathId) {
        this.learningPathId = learningPathId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getPrimaryGoalType() {
        return primaryGoalType;
    }

    public void setPrimaryGoalType(String primaryGoalType) {
        this.primaryGoalType = primaryGoalType;
    }

    public int getGoalCount() {
        return goalCount;
    }

    public void setGoalCount(int goalCount) {
        this.goalCount = goalCount;
    }

    public int getMilestoneCount() {
        return milestoneCount;
    }

    public void setMilestoneCount(int milestoneCount) {
        this.milestoneCount = milestoneCount;
    }

    public String getPriorityOrderSummary() {
        return priorityOrderSummary;
    }

    public void setPriorityOrderSummary(String priorityOrderSummary) {
        this.priorityOrderSummary = priorityOrderSummary;
    }

    public LocalDate getExpectedCompletionTimeline() {
        return expectedCompletionTimeline;
    }

    public void setExpectedCompletionTimeline(LocalDate expectedCompletionTimeline) {
        this.expectedCompletionTimeline = expectedCompletionTimeline;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getHighlightsSummary() {
        return highlightsSummary;
    }

    public void setHighlightsSummary(String highlightsSummary) {
        this.highlightsSummary = highlightsSummary;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}