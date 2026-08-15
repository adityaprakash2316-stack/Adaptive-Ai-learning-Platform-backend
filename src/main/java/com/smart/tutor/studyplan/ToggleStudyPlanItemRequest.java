package com.smart.tutor.studyplan;

public class ToggleStudyPlanItemRequest {

    private boolean completed;

    public ToggleStudyPlanItemRequest() {
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}