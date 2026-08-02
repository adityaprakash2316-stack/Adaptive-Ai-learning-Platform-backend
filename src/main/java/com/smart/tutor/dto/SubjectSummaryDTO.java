package com.smart.tutor.dto;

import com.smart.tutor.model.Subject;

public class SubjectSummaryDTO {
    private Long id;
    private String name;
    private String code;
    private Integer semesterNumber;
    private String description;

    public SubjectSummaryDTO() {}

    public static SubjectSummaryDTO from(Subject subject) {
        SubjectSummaryDTO dto = new SubjectSummaryDTO();
        dto.id = subject.getId();
        dto.name = subject.getName();
        dto.code = subject.getCode();
        dto.semesterNumber = subject.getSemesterNumber();
        dto.description = subject.getDescription();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Integer getSemesterNumber() { return semesterNumber; }
    public void setSemesterNumber(Integer semesterNumber) { this.semesterNumber = semesterNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}