package com.smart.tutor.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_concept_mastery",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "concept_id"}))
public class StudentConceptMastery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "concept_id", nullable = false)
    private Long conceptId;

    @Column(name = "mastery_score", nullable = false)
    private Double masteryScore = 0.0; // 0.0 - 1.0

    @Column(name = "last_practiced")
    private LocalDateTime lastPracticed;

    @Column(nullable = false)
    private Integer attempts = 0;

    public StudentConceptMastery() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public Double getMasteryScore() { return masteryScore; }
    public void setMasteryScore(Double masteryScore) { this.masteryScore = masteryScore; }

    public LocalDateTime getLastPracticed() { return lastPracticed; }
    public void setLastPracticed(LocalDateTime lastPracticed) { this.lastPracticed = lastPracticed; }

    public Integer getAttempts() { return attempts; }
    public void setAttempts(Integer attempts) { this.attempts = attempts; }
}
