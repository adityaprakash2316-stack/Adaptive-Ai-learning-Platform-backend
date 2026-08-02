package com.smart.tutor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AddSubjectRelationRequest {

    @NotNull
    private Long subjectId;

    @NotBlank
    private String relationType; // CURRENT, SELECTED, FAVORITE

    public AddSubjectRelationRequest() {}

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getRelationType() { return relationType; }
    public void setRelationType(String relationType) { this.relationType = relationType; }
}