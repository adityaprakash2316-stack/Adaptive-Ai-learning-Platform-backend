package com.smart.tutor.model;

import jakarta.persistence.*;

/**
 * Learning Planner: Semester Profile panel. Tags a subject as CURRENT,
 * SELECTED, or FAVORITE for a given student. A student can hold all three
 * relation types against the same subject (three separate rows).
 */
@Entity
@Table(name = "student_subject_relations")
public class StudentSubjectRelation {

    public enum RelationType { CURRENT, SELECTED, FAVORITE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type", nullable = false)
    private RelationType relationType;

    public StudentSubjectRelation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public RelationType getRelationType() { return relationType; }
    public void setRelationType(RelationType relationType) { this.relationType = relationType; }
}