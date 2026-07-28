package com.smart.tutor.educationalintelligence.validator;

public class EducationalIntelligenceValidationException extends RuntimeException {

    private final Long studentId;

    public EducationalIntelligenceValidationException(Long studentId, String message) {
        super(message);
        this.studentId = studentId;
    }

    public Long getStudentId() {
        return studentId;
    }
}
