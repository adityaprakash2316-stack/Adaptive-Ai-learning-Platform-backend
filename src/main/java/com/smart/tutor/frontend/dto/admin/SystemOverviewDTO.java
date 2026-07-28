package com.smart.tutor.frontend.dto.admin;

public record SystemOverviewDTO(long totalStudents, long totalTutoringSessions, long totalConcepts,
                                 long totalLessonsDelivered, long totalEducationalIntelligenceProfilesBuilt) {
}
