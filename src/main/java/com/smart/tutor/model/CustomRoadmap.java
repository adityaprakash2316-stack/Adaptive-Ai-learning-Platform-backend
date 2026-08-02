package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Learning Planner Mode 4: Custom Roadmap. Named CustomRoadmap (not
 * LearningRoadmap) to avoid colliding with the unrelated
 * com.smart.tutor.learningpath.LearningRoadmap DTO used by the AI-computed
 * learning path report -- same rename the frontend already applies
 * (CustomLearningRoadmap) for the same reason.
 */
@Entity
@Table(name = "custom_roadmaps")
public class CustomRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private String title;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public CustomRoadmap() {}

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}