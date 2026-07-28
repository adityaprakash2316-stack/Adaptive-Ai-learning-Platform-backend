package com.smart.tutor.dto;

import java.util.List;

public class StudentDashboardResponse {

    private Double overallMasteryPercent;
    private List<String> weakTopics;
    private List<String> strongTopics;
    private Integer totalHintUsage;
    private Integer learningStreakDays;
    private Integer totalTimeSpentMinutes;

    public StudentDashboardResponse() {}

    public Double getOverallMasteryPercent() { return overallMasteryPercent; }
    public void setOverallMasteryPercent(Double overallMasteryPercent) { this.overallMasteryPercent = overallMasteryPercent; }

    public List<String> getWeakTopics() { return weakTopics; }
    public void setWeakTopics(List<String> weakTopics) { this.weakTopics = weakTopics; }

    public List<String> getStrongTopics() { return strongTopics; }
    public void setStrongTopics(List<String> strongTopics) { this.strongTopics = strongTopics; }

    public Integer getTotalHintUsage() { return totalHintUsage; }
    public void setTotalHintUsage(Integer totalHintUsage) { this.totalHintUsage = totalHintUsage; }

    public Integer getLearningStreakDays() { return learningStreakDays; }
    public void setLearningStreakDays(Integer learningStreakDays) { this.learningStreakDays = learningStreakDays; }

    public Integer getTotalTimeSpentMinutes() { return totalTimeSpentMinutes; }
    public void setTotalTimeSpentMinutes(Integer totalTimeSpentMinutes) { this.totalTimeSpentMinutes = totalTimeSpentMinutes; }
}
