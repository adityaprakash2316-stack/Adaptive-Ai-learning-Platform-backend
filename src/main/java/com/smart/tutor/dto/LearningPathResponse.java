package com.smart.tutor.dto;

import java.util.List;

public class LearningPathResponse {

    private String nextConcept;
    private String reason;
    private List<String> studyOrder;

    public LearningPathResponse() {}

    public String getNextConcept() { return nextConcept; }
    public void setNextConcept(String nextConcept) { this.nextConcept = nextConcept; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public List<String> getStudyOrder() { return studyOrder; }
    public void setStudyOrder(List<String> studyOrder) { this.studyOrder = studyOrder; }
}
