package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "adaptation_audit")
public class AdaptationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tutor_session_id", nullable = false, unique = true)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "adaptation_count", nullable = false)
    private int adaptationCount;

    @Column(name = "average_session_performance", nullable = false)
    private double averageSessionPerformance;

    @Column(name = "reinforced_concept_count", nullable = false)
    private int reinforcedConceptCount;

    @Column(name = "flagged_concept_count", nullable = false)
    private int flaggedConceptCount;

    @Column(name = "final_adaptation_state", nullable = false)
    private String finalAdaptationState;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AdaptationAudit() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTutorSessionId() {
        return tutorSessionId;
    }

    public void setTutorSessionId(String tutorSessionId) {
        this.tutorSessionId = tutorSessionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public int getAdaptationCount() {
        return adaptationCount;
    }

    public void setAdaptationCount(int adaptationCount) {
        this.adaptationCount = adaptationCount;
    }

    public double getAverageSessionPerformance() {
        return averageSessionPerformance;
    }

    public void setAverageSessionPerformance(double averageSessionPerformance) {
        this.averageSessionPerformance = averageSessionPerformance;
    }

    public int getReinforcedConceptCount() {
        return reinforcedConceptCount;
    }

    public void setReinforcedConceptCount(int reinforcedConceptCount) {
        this.reinforcedConceptCount = reinforcedConceptCount;
    }

    public int getFlaggedConceptCount() {
        return flaggedConceptCount;
    }

    public void setFlaggedConceptCount(int flaggedConceptCount) {
        this.flaggedConceptCount = flaggedConceptCount;
    }

    public String getFinalAdaptationState() {
        return finalAdaptationState;
    }

    public void setFinalAdaptationState(String finalAdaptationState) {
        this.finalAdaptationState = finalAdaptationState;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
