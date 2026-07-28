package com.smart.tutor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MisconceptionRequest {

    @NotNull
    private Long conceptId;

    @NotBlank
    private String studentStatement;

    @NotBlank
    private String detectedMisconception;

    public MisconceptionRequest() {}

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public String getStudentStatement() { return studentStatement; }
    public void setStudentStatement(String studentStatement) { this.studentStatement = studentStatement; }

    public String getDetectedMisconception() { return detectedMisconception; }
    public void setDetectedMisconception(String detectedMisconception) { this.detectedMisconception = detectedMisconception; }
}
