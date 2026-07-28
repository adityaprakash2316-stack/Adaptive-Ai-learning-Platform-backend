package com.smart.tutor.dto;

import java.util.List;
import java.util.Map;

/**
 * Phase 2, Module 8 (Analytics extension). Rolls up StudentBehavior rows
 * into teacher-facing aggregates -- label distribution, per-source
 * counts, and a small "students to watch" list built from FRUSTRATED /
 * CONFUSED / NEEDS_PREREQUISITE label frequency. All counts, no
 * inference: this is descriptive statistics over logged rows.
 */
public class BehaviorAnalyticsResponse {

    private long totalBehaviors;
    private Map<String, Long> countsByLabel;
    private Map<String, Long> countsBySource;
    private Double averageConfidence;
    private Double averageHintLevel;
    private Double averageAttemptCount;
    private List<StudentWatchEntry> studentsToWatch;

    public BehaviorAnalyticsResponse() {}

    public static class StudentWatchEntry {
        private Long studentId;
        private long negativeSignalCount;
        private String mostCommonLabel;

        public StudentWatchEntry() {}

        public StudentWatchEntry(Long studentId, long negativeSignalCount, String mostCommonLabel) {
            this.studentId = studentId;
            this.negativeSignalCount = negativeSignalCount;
            this.mostCommonLabel = mostCommonLabel;
        }

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }

        public long getNegativeSignalCount() { return negativeSignalCount; }
        public void setNegativeSignalCount(long negativeSignalCount) { this.negativeSignalCount = negativeSignalCount; }

        public String getMostCommonLabel() { return mostCommonLabel; }
        public void setMostCommonLabel(String mostCommonLabel) { this.mostCommonLabel = mostCommonLabel; }
    }

    public long getTotalBehaviors() { return totalBehaviors; }
    public void setTotalBehaviors(long totalBehaviors) { this.totalBehaviors = totalBehaviors; }

    public Map<String, Long> getCountsByLabel() { return countsByLabel; }
    public void setCountsByLabel(Map<String, Long> countsByLabel) { this.countsByLabel = countsByLabel; }

    public Map<String, Long> getCountsBySource() { return countsBySource; }
    public void setCountsBySource(Map<String, Long> countsBySource) { this.countsBySource = countsBySource; }

    public Double getAverageConfidence() { return averageConfidence; }
    public void setAverageConfidence(Double averageConfidence) { this.averageConfidence = averageConfidence; }

    public Double getAverageHintLevel() { return averageHintLevel; }
    public void setAverageHintLevel(Double averageHintLevel) { this.averageHintLevel = averageHintLevel; }

    public Double getAverageAttemptCount() { return averageAttemptCount; }
    public void setAverageAttemptCount(Double averageAttemptCount) { this.averageAttemptCount = averageAttemptCount; }

    public List<StudentWatchEntry> getStudentsToWatch() { return studentsToWatch; }
    public void setStudentsToWatch(List<StudentWatchEntry> studentsToWatch) { this.studentsToWatch = studentsToWatch; }
}
