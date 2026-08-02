package com.smart.tutor.dto;

import java.util.List;

public class StudentAcademicProfileDTO {
    private Long studentId;
    private Integer currentSemester;
    private String branch;
    private String course;
    private String academicYear;
    private List<SubjectSummaryDTO> currentSubjects;
    private List<SubjectSummaryDTO> selectedSubjects;
    private List<SubjectSummaryDTO> favoriteSubjects;

    public StudentAcademicProfileDTO() {}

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

    public List<SubjectSummaryDTO> getCurrentSubjects() { return currentSubjects; }
    public void setCurrentSubjects(List<SubjectSummaryDTO> currentSubjects) { this.currentSubjects = currentSubjects; }

    public List<SubjectSummaryDTO> getSelectedSubjects() { return selectedSubjects; }
    public void setSelectedSubjects(List<SubjectSummaryDTO> selectedSubjects) { this.selectedSubjects = selectedSubjects; }

    public List<SubjectSummaryDTO> getFavoriteSubjects() { return favoriteSubjects; }
    public void setFavoriteSubjects(List<SubjectSummaryDTO> favoriteSubjects) { this.favoriteSubjects = favoriteSubjects; }
}