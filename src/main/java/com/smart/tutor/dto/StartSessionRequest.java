package com.smart.tutor.dto;

import jakarta.validation.constraints.NotNull;

public class StartSessionRequest {

    @NotNull
    private Long studentId;

    @NotNull
    private Long conceptId;

    public StartSessionRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }
}
