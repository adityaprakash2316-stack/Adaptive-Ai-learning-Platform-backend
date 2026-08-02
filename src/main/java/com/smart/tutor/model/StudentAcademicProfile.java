package com.smart.tutor.model;

import jakarta.persistence.*;

/**
 * Learning Planner: Semester Profile panel. One row per student, keyed
 * directly by studentId (no surrogate id) since it's a 1:1 extension of
 * Student, not an independent entity.
 */
@Entity
@Table(name = "student_academic_profiles")
public class StudentAcademicProfile {

    @Id
    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "current_semester")
    private Integer currentSemester;

    private String branch;

    private String course;

    @Column(name = "academic_year")
    private String academicYear;

    public StudentAcademicProfile() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
}