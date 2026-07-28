package com.smart.tutor.personalization.dto;

import com.smart.tutor.personalization.StudyPatternAnalyzer;

import java.util.Map;

public class StudyPatternResponse {

    private Long studentId;
    private String preferredTimeOfDay;
    private double sessionFrequencyPerWeek;
    private double averageSessionDurationMinutes;
    private double consistencyScore;
    private Map<String, Double> performanceByTimeOfDay;
    private String bestPerformingTimeOfDay;
    private double confidence;

    public StudyPatternResponse() {}

    public static StudyPatternResponse from(Long studentId, StudyPatternAnalyzer.Result result) {
        StudyPatternResponse dto = new StudyPatternResponse();
        dto.studentId = studentId;
        dto.preferredTimeOfDay = result.preferredTimeOfDay().name();
        dto.sessionFrequencyPerWeek = result.sessionFrequencyPerWeek();
        dto.averageSessionDurationMinutes = result.averageSessionDurationMinutes();
        dto.consistencyScore = result.consistencyScore();
        dto.performanceByTimeOfDay = result.performanceByTimeOfDay().entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(e -> e.getKey().name(), Map.Entry::getValue));
        dto.bestPerformingTimeOfDay = result.bestPerformingTimeOfDay().name();
        dto.confidence = result.confidence().value();
        return dto;
    }

    public Long getStudentId() { return studentId; }
    public String getPreferredTimeOfDay() { return preferredTimeOfDay; }
    public double getSessionFrequencyPerWeek() { return sessionFrequencyPerWeek; }
    public double getAverageSessionDurationMinutes() { return averageSessionDurationMinutes; }
    public double getConsistencyScore() { return consistencyScore; }
    public Map<String, Double> getPerformanceByTimeOfDay() { return performanceByTimeOfDay; }
    public String getBestPerformingTimeOfDay() { return bestPerformingTimeOfDay; }
    public double getConfidence() { return confidence; }
}
