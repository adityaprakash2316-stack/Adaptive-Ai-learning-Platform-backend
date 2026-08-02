package com.smart.tutor.dto;

public class ReviewDueDTO {
    private Long conceptId;
    private String conceptName;
    private double masteryScore;
    private double estimatedRetention;
    private long daysSinceLastPracticed;

    public ReviewDueDTO(Long conceptId, String conceptName, double masteryScore,
                         double estimatedRetention, long daysSinceLastPracticed) {
        this.conceptId = conceptId;
        this.conceptName = conceptName;
        this.masteryScore = masteryScore;
        this.estimatedRetention = estimatedRetention;
        this.daysSinceLastPracticed = daysSinceLastPracticed;
    }

    public Long getConceptId() { return conceptId; }
    public String getConceptName() { return conceptName; }
    public double getMasteryScore() { return masteryScore; }
    public double getEstimatedRetention() { return estimatedRetention; }
    public long getDaysSinceLastPracticed() { return daysSinceLastPracticed; }
}