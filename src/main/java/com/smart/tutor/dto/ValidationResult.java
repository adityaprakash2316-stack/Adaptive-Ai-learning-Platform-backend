package com.smart.tutor.dto;

import java.util.List;

public class ValidationResult {

    private boolean valid;
    private List<String> issues;

    public ValidationResult() {}

    public ValidationResult(boolean valid, List<String> issues) {
        this.valid = valid;
        this.issues = issues;
    }

    public static ValidationResult ok() {
        return new ValidationResult(true, List.of());
    }

    public static ValidationResult invalid(List<String> issues) {
        return new ValidationResult(false, issues);
    }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public List<String> getIssues() { return issues; }
    public void setIssues(List<String> issues) { this.issues = issues; }
}
