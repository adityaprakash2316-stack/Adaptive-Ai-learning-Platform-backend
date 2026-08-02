package com.smart.tutor.dto;

/** PUT body for updating a student's academic profile. All fields optional -- only non-null fields are applied. */
public class UpdateAcademicProfilePayload {
    private Integer currentSemester;
    private String branch;
    private String course;
    private String academicYear;

    public UpdateAcademicProfilePayload() {}

    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
}