package com.smart.tutor.dto;

import java.util.List;

public class ProgressReportResponse {

    private String periodType; // WEEKLY, MONTHLY
    private Double overallMasteryPercent;
    private List<String> strengths;
    private List<String> weaknesses;
    private Integer learningStreakDays;
    private Integer timeSpentMinutes;
    private List<String> recommendedTopics;
    private String studyPlan;
    private String predictedImprovement;

    public ProgressReportResponse() {}

    public String getPeriodType() { return periodType; }
    public void setPeriodType(String periodType) { this.periodType = periodType; }

    public Double getOverallMasteryPercent() { return overallMasteryPercent; }
    public void setOverallMasteryPercent(Double overallMasteryPercent) { this.overallMasteryPercent = overallMasteryPercent; }

    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }

    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }

    public Integer getLearningStreakDays() { return learningStreakDays; }
    public void setLearningStreakDays(Integer learningStreakDays) { this.learningStreakDays = learningStreakDays; }

    public Integer getTimeSpentMinutes() { return timeSpentMinutes; }
    public void setTimeSpentMinutes(Integer timeSpentMinutes) { this.timeSpentMinutes = timeSpentMinutes; }

    public List<String> getRecommendedTopics() { return recommendedTopics; }
    public void setRecommendedTopics(List<String> recommendedTopics) { this.recommendedTopics = recommendedTopics; }

    public String getStudyPlan() { return studyPlan; }
    public void setStudyPlan(String studyPlan) { this.studyPlan = studyPlan; }

    public String getPredictedImprovement() { return predictedImprovement; }
    public void setPredictedImprovement(String predictedImprovement) { this.predictedImprovement = predictedImprovement; }
}
