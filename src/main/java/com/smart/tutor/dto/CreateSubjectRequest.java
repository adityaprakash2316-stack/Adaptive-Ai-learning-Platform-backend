package com.smart.tutor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateSubjectRequest {

    @NotBlank
    @Size(max = 255, message = "Subject name must be 255 characters or fewer")
    private String name;

    @Size(max = 50, message = "Code must be 50 characters or fewer")
    private String code;

    private Integer semesterNumber;

    @Size(max = 2000, message = "Description must be 2000 characters or fewer")
    private String description;

    public CreateSubjectRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Integer getSemesterNumber() { return semesterNumber; }
    public void setSemesterNumber(Integer semesterNumber) { this.semesterNumber = semesterNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}